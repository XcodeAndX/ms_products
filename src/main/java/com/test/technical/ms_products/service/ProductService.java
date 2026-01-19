package com.test.technical.ms_products.service;


import com.test.technical.ms_products.exception.NotFoundException;
import com.test.technical.ms_products.persistence.entity.ProductEntity;
import com.test.technical.ms_products.persistence.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public ProductEntity create(String name, BigDecimal price) {
        ProductEntity p = new ProductEntity(UUID.randomUUID(), name, price);
        return repo.save(p);
    }

    public ProductEntity getById(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    public Page<ProductEntity> list(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public ProductEntity update(UUID id, String name, BigDecimal price) {
        ProductEntity p = getById(id);
        if (name != null) p.setName(name);
        if (price != null) p.setPrice(price);
        return repo.save(p);
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Product not found");
        }
        repo.deleteById(id);
    }
}
