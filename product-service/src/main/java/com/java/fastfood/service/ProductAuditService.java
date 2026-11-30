package com.java.fastfood.service;

import com.java.fastfood.audit.AuditRevisionEntity;
import com.java.fastfood.domain.dto.ProductRevisionResponse;
import com.java.fastfood.domain.model.Product;
import com.java.fastfood.exception.ProductNotFoundException;
import com.java.fastfood.repository.ProductRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductAuditService {

    private final EntityManager entityManager;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<ProductRevisionResponse> getProductHistory(Integer productId) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        List<Object[]> revisions = auditReader.createQuery()
                .forRevisionsOfEntity(Product.class, false, true)
                .add(AuditEntity.id().eq(productId))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();

        if (revisions.isEmpty() && !productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        return revisions.stream()
                .map(row -> {
                    Product snapshot = (Product) row[0];
                    AuditRevisionEntity revEntity = (AuditRevisionEntity) row[1];
                    RevisionType revType = (RevisionType) row[2];

                    return new ProductRevisionResponse(
                            revEntity.getId(),
                            revType.name(),
                            revEntity.getAuthor(),
                            Instant.ofEpochMilli(revEntity.getTimestamp()),
                            snapshot.getId(),
                            snapshot.getName(),
                            snapshot.getCategory(),
                            snapshot.getPrice(),
                            snapshot.getStockQuantity(),
                            snapshot.isActive()
                    );
                })
                .toList();
    }
}