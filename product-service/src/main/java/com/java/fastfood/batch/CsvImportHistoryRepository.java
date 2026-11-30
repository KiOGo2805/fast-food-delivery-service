package com.java.fastfood.batch;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CsvImportHistoryRepository extends JpaRepository<CsvImportHistory, Long> {
    Optional<CsvImportHistory> findFirstByFileHashOrderByCreatedAtDesc(String fileHash);
}