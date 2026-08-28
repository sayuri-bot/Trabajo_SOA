package com.ic.ProductMS.service.impl;

import com.ic.ProductMS.dto.response.CategoryResponseDTO;
import com.ic.ProductMS.entity.Category;
import com.ic.ProductMS.exception.ResourceNotFoundException;
import com.ic.ProductMS.mapper.CategoryMapper;
import com.ic.ProductMS.repository.CategoryRepository;
import com.ic.ProductMS.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryResponseDTO> getAllCategories() {
        log.info("Listando todas las categorías");

        List<Category> categories = categoryRepository.findAll();

        return categories.stream()
                .map(categoryMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryResponseDTO getCategoryById(Long id) {
        log.info("Buscando categoría por ID: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró la categoría con ID: %d", id)
                ));

        return categoryMapper.toResponseDTO(category);
    }
}
