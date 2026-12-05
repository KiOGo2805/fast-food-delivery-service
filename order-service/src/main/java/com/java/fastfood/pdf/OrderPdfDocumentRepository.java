package com.java.fastfood.pdf;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderPdfDocumentRepository extends JpaRepository<OrderPdfDocument, Long> {
    Optional<OrderPdfDocument> findByOrderIdAndDocumentType(Integer orderId, String documentType);
}