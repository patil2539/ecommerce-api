package com.fresher.ecommerce.service;

import com.fresher.ecommerce.dto.request.CategoryRequest;
import com.fresher.ecommerce.dto.response.CategoryResponse;
import com.fresher.ecommerce.entity.Category;
import com.fresher.ecommerce.exception.BadRequestException;
import com.fresher.ecommerce.exception.ResourceNotFoundException;
import com.fresher.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse create(CategoryRequest request) {
        categoryRepository.findByNameIgnoreCase(request.getName()).ifPresent(c -> {
            throw new BadRequestException("Category already exists: " + request.getName());
        });

        Category category = Category.builder().name(request.getName()).build();
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }
}
