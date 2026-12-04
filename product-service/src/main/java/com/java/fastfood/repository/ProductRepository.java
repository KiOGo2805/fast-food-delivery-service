package com.java.fastfood.repository;

import com.java.fastfood.domain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    Optional<Product> findFirstByNameIgnoreCaseOrderByIdAsc(String name);
}