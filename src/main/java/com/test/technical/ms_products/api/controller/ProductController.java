package com.test.technical.ms_products.api.controller;


import com.test.technical.ms_products.api.dto.*;
import com.test.technical.ms_products.exception.BadRequestException;
import com.test.technical.ms_products.persistence.entity.ProductEntity;
import com.test.technical.ms_products.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(value = "/products", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductController {
    private static final String TYPE_PRODUCTS = "products";

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // -------------------------
    // CREATE
    // -------------------------
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public JsonApiResponse<JsonApiData<ProductAttributes>> create(
            @Valid @RequestBody JsonApiRequest<ProductCreateAttributes> request
    ) {
        validateType(request);

        ProductCreateAttributes attrs = request.getData().getAttributes();
        ProductEntity saved = service.create(attrs.getName(), attrs.getPrice());

        return new JsonApiResponse<>(
                toJsonApiData(saved)
        );
    }

    // -------------------------
    // GET BY ID
    // -------------------------
    @GetMapping("/{id}")
    public JsonApiResponse<JsonApiData<ProductAttributes>> getById(@PathVariable UUID id) {
        ProductEntity p = service.getById(id);
        return new JsonApiResponse<>(toJsonApiData(p));
    }

    // -------------------------
    // UPDATE (JSON:API sugiere PATCH)
    // -------------------------
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public JsonApiResponse<JsonApiData<ProductAttributes>> update(
            @PathVariable UUID id,
            @Valid @RequestBody JsonApiRequest<ProductUpdateAttributes> request
    ) {
        validateType(request);

        ProductUpdateAttributes attrs = request.getData().getAttributes();
        // Permite parcial: si vienen nulls no actualiza ese campo (service lo maneja)
        ProductEntity updated = service.update(id, attrs.getName(), attrs.getPrice());

        return new JsonApiResponse<>(toJsonApiData(updated));
    }

    // -------------------------
    // DELETE
    // -------------------------
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    // -------------------------
    // LIST + PAGINATION SIMPLE
    // JSON:API: page[number], page[size]
    // -------------------------
    @GetMapping
    public JsonApiResponse<List<JsonApiData<ProductAttributes>>> list(
            @RequestParam(name = "page[number]", defaultValue = "1") int pageNumber,
            @RequestParam(name = "page[size]", defaultValue = "10") int pageSize
    ) {
        if (pageNumber < 1) throw new BadRequestException("page[number] must be >= 1");
        if (pageSize < 1 || pageSize > 100) throw new BadRequestException("page[size] must be between 1 and 100");

        PageRequest pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.by("createdAt").descending());
        Page<ProductEntity> page = service.list(pageable);

        List<JsonApiData<ProductAttributes>> data = page.getContent()
                .stream()
                .map(this::toJsonApiData)
                .toList();

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("pageNumber", pageNumber);
        meta.put("pageSize", pageSize);
        meta.put("totalElements", page.getTotalElements());
        meta.put("totalPages", page.getTotalPages());

        return new JsonApiResponse<>(data, meta);
    }

    // -------------------------
    // Helpers
    // -------------------------
    private void validateType(JsonApiRequest<?> request) {
        if (request == null || request.getData() == null) {
            throw new BadRequestException("Request body must contain data");
        }
        if (request.getData().getType() == null || request.getData().getType().isBlank()) {
            throw new BadRequestException("data.type is required");
        }
        if (!TYPE_PRODUCTS.equals(request.getData().getType())) {
            throw new BadRequestException("Invalid data.type. Expected: " + TYPE_PRODUCTS);
        }
        if (request.getData().getAttributes() == null) {
            throw new BadRequestException("data.attributes is required");
        }
    }

    private JsonApiData<ProductAttributes> toJsonApiData(ProductEntity entity) {
        ProductAttributes attrs = new ProductAttributes(entity.getName(), entity.getPrice());
        return new JsonApiData<>(TYPE_PRODUCTS, entity.getId().toString(), attrs);
    }
}
