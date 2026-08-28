package com.ic.ProductMS.service.impl;

import com.ic.ProductMS.dto.request.ProductRequestDTO;
import com.ic.ProductMS.dto.response.ProductResponseDTO;
import com.ic.ProductMS.entity.Brand;
import com.ic.ProductMS.entity.Category;
import com.ic.ProductMS.entity.Product;
import com.ic.ProductMS.exception.DuplicateResourceException;
import com.ic.ProductMS.exception.ResourceNotFoundException;
import com.ic.ProductMS.mapper.ProductMapper;
import com.ic.ProductMS.repository.BrandRepository;
import com.ic.ProductMS.repository.CategoryRepository;
import com.ic.ProductMS.repository.ProductRepository;
import com.ic.ProductMS.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        log.info("Intentando crear producto con SKU: {}", requestDTO.getSku());

        if (productRepository.existsBySku(requestDTO.getSku())) {
            throw new DuplicateResourceException(
                    String.format("Ya existe un producto con SKU: %s", requestDTO.getSku())
            );
        }

        Category category = resolveCategory(requestDTO.getCategoryId());
        Brand brand = resolveBrand(requestDTO.getBrandId());

        Product product = productMapper.toEntity(requestDTO, category, brand);
        Product savedProduct = productRepository.save(product);

        log.info("Producto creado exitosamente con ID: {}", savedProduct.getId());

        return productMapper.toResponseDTO(savedProduct);
    }

    @Override
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        log.info("Intentando actualizar producto con ID: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró el producto con ID: %d", id)
                ));

        if (!existingProduct.getSku().equals(requestDTO.getSku()) &&
                productRepository.existsBySku(requestDTO.getSku())) {
            throw new DuplicateResourceException(
                    String.format("El SKU %s ya está registrado por otro producto", requestDTO.getSku())
            );
        }

        Category category = resolveCategory(requestDTO.getCategoryId());
        Brand brand = resolveBrand(requestDTO.getBrandId());

        productMapper.updateEntityFromRequest(requestDTO, existingProduct, category, brand);
        Product updatedProduct = productRepository.save(existingProduct);

        log.info("Producto actualizado exitosamente con ID: {}", updatedProduct.getId());

        return productMapper.toResponseDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("Intentando eliminar producto con ID: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    String.format("No se encontró el producto con ID: %d", id)
            );
        }

        productRepository.deleteById(id);
        log.info("Producto eliminado exitosamente con ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        log.info("Buscando producto por ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró el producto con ID: %d", id)
                ));

        return productMapper.toResponseDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductBySku(String sku) {
        log.info("Buscando producto por SKU: {}", sku);

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró el producto con SKU: %s", sku)
                ));

        return productMapper.toResponseDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        log.info("Listando todos los productos");

        return productRepository.findAll().stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByCategory(Long categoryId) {
        log.info("Listando productos por categoría ID: {}", categoryId);

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    String.format("No se encontró la categoría con ID: %d", categoryId)
            );
        }

        return productRepository.findByCategoryId(categoryId).stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByBrand(Long brandId) {
        log.info("Listando productos por marca ID: {}", brandId);

        if (!brandRepository.existsById(brandId)) {
            throw new ResourceNotFoundException(
                    String.format("No se encontró la marca con ID: %d", brandId)
            );
        }

        return productRepository.findByBrandId(brandId).stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getActiveProducts() {
        log.info("Listando productos activos");

        return productRepository.findByActiveTrue().stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }

    private Category resolveCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró la categoría con ID: %d", categoryId)
                ));
    }

    private Brand resolveBrand(Long brandId) {
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró la marca con ID: %d", brandId)
                ));
    }
}
