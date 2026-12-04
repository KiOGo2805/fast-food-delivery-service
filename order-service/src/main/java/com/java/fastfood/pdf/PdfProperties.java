package com.java.fastfood.pdf;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.pdf")
public class PdfProperties {

    private String fontPath = "fonts/app-font.ttf";
    private String fontFamily = "AppFont";
    private String timezone = "Europe/Kyiv";
    private AdminReport adminReport = new AdminReport();

    @Getter
    @Setter
    public static class AdminReport {
        private int maxRecords = 50;
    }
}