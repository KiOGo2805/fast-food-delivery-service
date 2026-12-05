package com.java.fastfood.pdf;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "order_pdf_documents")
@Getter
@Setter
@NoArgsConstructor
public class OrderPdfDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Integer orderId;

    @Column(name = "document_type", nullable = false, length = 32)
    private String documentType;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "content_sha256", nullable = false, length = 64)
    private String contentSha256;

    @Lob
    @Column(name = "pdf_content", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] pdfContent;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private Instant generatedAt = Instant.now();

    public OrderPdfDocument(
            Integer orderId,
            String documentType,
            String fileName,
            String contentSha256,
            byte[] pdfContent) {
        this.orderId = orderId;
        this.documentType = documentType;
        this.fileName = fileName;
        this.contentSha256 = contentSha256;
        this.pdfContent = pdfContent;
    }
}