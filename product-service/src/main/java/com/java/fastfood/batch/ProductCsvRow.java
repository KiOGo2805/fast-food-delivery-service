package com.java.fastfood.batch;

import lombok.Getter;
import lombok.Setter;
import org.springframework.batch.item.ItemCountAware;

@Getter
@Setter
public class ProductCsvRow implements ItemCountAware {

    private int itemCount;
    private String name;
    private String description;
    private String category;
    private String price;
    private String stockQuantity;
    private String active;

    /** Номер рядка у CSV-файлі з урахуванням пропущеного заголовка (1-й рядок) */
    public int getLineNumber() {
        return itemCount + 1;
    }
}