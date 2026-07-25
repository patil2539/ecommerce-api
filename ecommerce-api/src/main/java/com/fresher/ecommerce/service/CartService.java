package com.fresher.ecommerce.service;

import com.fresher.ecommerce.dto.request.CartItemRequest;
import com.fresher.ecommerce.dto.response.CartItemResponse;
import com.fresher.ecommerce.dto.response.CartResponse;
import com.fresher.ecommerce.entity.Cart;
import com.fresher.ecommerce.entity.CartItem;
import com.fresher.ecommerce.entity.Product;
import com.fresher.ecommerce.entity.User;
import com.fresher.ecommerce.exception.BadRequestException;
import com.fresher.ecommerce.exception.ResourceNotFoundException;
import com.fresher.ecommerce.repository.CartItemRepository;
import com.fresher.ecommerce.repository.CartRepository;
import com.fresher.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional
    public CartResponse getCart(String email) {
        Cart cart = getOrCreateCart(email);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse addItem(String email, CartItemRequest request) {
        Cart cart = getOrCreateCart(email);
        Product product = productService.getEntityById(request.getProductId());

        if (product.getStock() < request.getQuantity()) {
            throw new BadRequestException("Not enough stock for product: " + product.getName());
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(CartItem.builder().cart(cart).product(product).quantity(0).build());

        item.setQuantity(item.getQuantity() + request.getQuantity());
        cartItemRepository.save(item);

        Cart refreshed = cartRepository.findById(cart.getId()).orElseThrow();
        return toResponse(refreshed);
    }

    @Transactional
    public CartResponse updateItem(String email, Long itemId, Integer quantity) {
        Cart cart = getOrCreateCart(email);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("This item does not belong to your cart");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        Cart refreshed = cartRepository.findById(cart.getId()).orElseThrow();
        return toResponse(refreshed);
    }

    @Transactional
    public CartResponse removeItem(String email, Long itemId) {
        return updateItem(email, itemId, 0);
    }

    Cart getOrCreateCart(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    void clearCart(Cart cart) {
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private CartResponse toResponse(Cart cart) {
        double total = cart.getItems().stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum();

        return CartResponse.builder()
                .id(cart.getId())
                .items(cart.getItems().stream().map(this::toItemResponse).toList())
                .totalAmount(total)
                .build();
    }

    private CartItemResponse toItemResponse(CartItem item) {
        return CartItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .price(item.getProduct().getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getProduct().getPrice() * item.getQuantity())
                .build();
    }
}
