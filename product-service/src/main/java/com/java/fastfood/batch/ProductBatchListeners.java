package com.java.fastfood.batch;

import com.java.fastfood.domain.model.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class ProductBatchListeners implements StepExecutionListener, SkipListener<ProductCsvRow, Product> {

    public static final String BATCH_IDENTITY = "batch-csv-import";

    @Override
    public void beforeStep(StepExecution stepExecution) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                BATCH_IDENTITY,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_BATCH"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        SecurityContextHolder.clearContext();
        return stepExecution.getExitStatus();
    }

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException parseException) {
            log.warn("[SpringBatch][SKIP][READ] Рядок #{}: помилка парсингу CSV — {}",
                    parseException.getLineNumber(), parseException.getMessage());
        } else {
            log.warn("[SpringBatch][SKIP][READ] Помилка читання рядка — {}", t.getMessage());
        }
    }

    @Override
    public void onSkipInProcess(ProductCsvRow item, Throwable t) {
        log.warn("[SpringBatch][SKIP][PROCESS] Рядок #{} (name='{}'): {}",
                item.getLineNumber(), item.getName(), t.getMessage());
    }

    @Override
    public void onSkipInWrite(Product item, Throwable t) {
        log.warn("[SpringBatch][SKIP][WRITE] Товар '{}': помилка запису в БД — {}",
                item.getName(), t.getMessage());
    }
}