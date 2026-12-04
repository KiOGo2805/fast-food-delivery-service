package com.java.fastfood.pdf;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Component
public class PdfFontStartupValidator {

    private final String fontPath;

    public PdfFontStartupValidator(
            @Value("${app.pdf.font-path:fonts/app-font.ttf}") String fontPath) {
        this.fontPath = fontPath;
    }

    @PostConstruct
    public void validateFontExistsAndReadable() {
        ClassPathResource resource = new ClassPathResource(fontPath);
        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException(
                    "Required Cyrillic PDF font is missing or unreadable at classpath:" + fontPath);
        }

        try (InputStream inputStream = resource.getInputStream()) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            log.info("Verified embedded PDF font '{}' from classpath:{}", font.getFontName(), fontPath);
        } catch (FontFormatException | IOException e) {
            throw new IllegalStateException(
                    "Embedded PDF font at classpath:" + fontPath + " is corrupted or not a valid TTF file", e);
        }
    }
}