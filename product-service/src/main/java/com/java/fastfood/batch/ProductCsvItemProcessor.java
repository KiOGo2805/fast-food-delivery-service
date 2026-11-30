package com.java.fastfood.batch;

import com.java.fastfood.domain.model.Product;
import com.java.fastfood.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ProductCsvItemProcessor implements ItemProcessor<ProductCsvRow, Product> {

    private final ProductRepository productRepository;

    @Override
    public Product process(ProductCsvRow row) {
        int line = row.getLineNumber();

        String name = trim(row.getName());
        String description = trim(row.getDescription());
        String category = trim(row.getCategory());

        if (name.isEmpty() || name.length() > 255) {
            throw new CsvRowValidationException(line, "Некоректна назва товару (порожня або > 255 символів)");
        }
        if (description.isEmpty() || description.length() > 511) {
            throw new CsvRowValidationException(line, "Некоректний опис товару (порожній або > 511 символів)");
        }
        if (category.isEmpty() || category.length() > 64) {
            throw new CsvRowValidationException(line, "Некоректна категорія товару (порожня або > 64 символів)");
        }

        BigDecimal price = parsePrice(row.getPrice(), line);
        int stockQuantity = parseStock(row.getStockQuantity(), line);
        boolean active = parseActive(row.getActive(), line);

        return productRepository.findByNameIgnoreCase(name)
                .map(existing -> updateIfChanged(existing, name, description, category, price, stockQuantity, active))
                .orElseGet(() -> createNew(name, description, category, price, stockQuantity, active));
    }

    private Product updateIfChanged(
            Product existing,
            String name,
            String description,
            String category,
            BigDecimal price,
            int stockQuantity,
            boolean active) {

        boolean unchanged = Objects.equals(existing.getName(), name)
                && Objects.equals(existing.getDescription(), description)
                && Objects.equals(existing.getCategory(), category)
                && existing.getPrice() != null && existing.getPrice().compareTo(price) == 0
                && Objects.equals(existing.getStockQuantity(), stockQuantity)
                && existing.isActive() == active;

        if (unchanged) {
            return null; // Відфільтровуємо незмінений рядок
        }

        existing.setName(name);
        existing.setDescription(description);
        existing.setCategory(category);
        existing.setPrice(price);
        existing.setStockQuantity(stockQuantity);
        existing.setActive(active);
        return existing;
    }

    private Product createNew(
            String name,
            String description,
            String category,
            BigDecimal price,
            int stockQuantity,
            boolean active) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setActive(active);
        return product;
    }

    private BigDecimal parsePrice(String raw, int line) {
        try {
            BigDecimal value = new BigDecimal(trim(raw));
            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                throw new CsvRowValidationException(line, "Ціна має бути більшою за 0, отримано: " + raw);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new CsvRowValidationException(line, "Невалідний формат ціни: '" + raw + "'");
        }
    }

    private int parseStock(String raw, int line) {
        try {
            int value = Integer.parseInt(trim(raw));
            if (value < 0) {
                throw new CsvRowValidationException(line, "Залишок на складі не може бути від'ємним: " + raw);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new CsvRowValidationException(line, "Невалідний формат кількості на складі: '" + raw + "'");
        }
    }

    private boolean parseActive(String raw, int line) {
        String normalized = trim(raw);
        if (normalized.isEmpty()) {
            return true;
        }
        if ("true".equalsIgnoreCase(normalized) || "false".equalsIgnoreCase(normalized)) {
            return Boolean.parseBoolean(normalized);
        }
        throw new CsvRowValidationException(line, "Поле active має бути true або false, отримано: '" + raw + "'");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}