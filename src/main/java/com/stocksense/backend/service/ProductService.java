package com.stocksense.backend.service;

import com.stocksense.backend.dto.request.ProductRequest;
import com.stocksense.backend.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse create(ProductRequest request);

    ProductResponse getById(Long id);

    List<ProductResponse> getAll();

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);
}
