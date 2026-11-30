package com.java.fastfood.controller;

import com.java.fastfood.annotation.ClientInfo;
import com.java.fastfood.annotation.ClientInfoData;
import com.java.fastfood.annotation.PostCreated;
import com.java.fastfood.domain.dto.ProductCreateRequest;
import com.java.fastfood.domain.dto.ProductResponse;
import com.java.fastfood.domain.dto.ProductRevisionResponse;
import com.java.fastfood.domain.dto.ProductUpdateRequest;
import com.java.fastfood.service.ProductAuditService;
import com.java.fastfood.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "${ORDER_SERVICE_PUBLIC_ORIGIN:http://localhost:8081}")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductAuditService productAuditService;

    @GetMapping
    public List<ProductResponse> listAll() {
        return productService.listAll();
    }

    @GetMapping("/info")
    public ClientInfoData getClientInfo(@ClientInfo ClientInfoData clientInfo) {
        return clientInfo;
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Integer id) {
        return productService.getById(id);
    }

    @PostCreated
    public ProductResponse create(@Valid @RequestBody ProductCreateRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Integer id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse setActive(@PathVariable Integer id, @RequestParam boolean active) {
        return productService.setActive(id, active);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Integer id) {
        productService.delete(id);
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductRevisionResponse> getHistory(@PathVariable Integer id) {
        return productAuditService.getProductHistory(id);
    }
}
