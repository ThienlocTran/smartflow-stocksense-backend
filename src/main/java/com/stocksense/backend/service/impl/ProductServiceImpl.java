package com.stocksense.backend.service.impl;

import com.stocksense.backend.dto.request.ProductRequest;
import com.stocksense.backend.dto.response.ProductResponse;
import com.stocksense.backend.entity.Product;
import com.stocksense.backend.exception.ResourceNotFoundException;
import com.stocksense.backend.repository.ProductRepository;
import com.stocksense.backend.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            log.warn("Duplicate SKU: {}", request.getSku());
            throw new IllegalArgumentException("SKU already exists: " + request.getSku());
        }
        log.info("Creating product, SKU: {}", request.getSku());
        Product product = mapToEntity(request);
        return mapToResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found, id: {}", id);
                    return new ResourceNotFoundException("Product not found with id: " + id);
                });
        return mapToResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        log.info("Updating product id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Only reject duplicate SKU if it belongs to a different product
        productRepository.findBySku(request.getSku())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("SKU already exists: " + request.getSku());
                });

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setUnit(request.getUnit());
        product.setCategory(request.getCategory());
        product.setMinStockThreshold(request.getMinStockThreshold());

        return mapToResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting product id: {}", id);
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    private Product mapToEntity(ProductRequest request) {
        Product product = new Product();
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setUnit(request.getUnit());
        product.setCategory(request.getCategory());
        product.setMinStockThreshold(request.getMinStockThreshold());
        return product;
    }

    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setSku(product.getSku());
        response.setName(product.getName());
        response.setUnit(product.getUnit());
        response.setCategory(product.getCategory());
        response.setMinStockThreshold(product.getMinStockThreshold());
        response.setCreatedAt(product.getCreatedAt());
        return response;
    }
}
