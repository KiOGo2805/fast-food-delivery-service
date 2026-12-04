package com.java.fastfood.pdf;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfRenderService {

    private final Configuration freemarkerConfiguration;
    private final PdfProperties pdfProperties;

    public byte[] renderPdf(String templateName, Map<String, Object> model) {
        String xhtml = renderTemplateToXhtml(templateName, model);
        return convertXhtmlToPdfBytes(xhtml, templateName);
    }

    private String renderTemplateToXhtml(String templateName, Map<String, Object> model) {
        try {
            Template template = freemarkerConfiguration.getTemplate(templateName);
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            String result = writer.toString();
            if (result.isBlank()) {
                throw new PdfGenerationException("Rendered XHTML is empty for template: " + templateName);
            }
            return result;
        } catch (PdfGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.error("FreeMarker template rendering failed for '{}': {}", templateName, e.getMessage(), e);
            throw new PdfGenerationException("Failed to render PDF template '" + templateName + "': " + e.getMessage(), e);
        }
    }

    private byte[] convertXhtmlToPdfBytes(String xhtml, String templateName) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.useFont(
                    () -> {
                        try {
                            return new ClassPathResource(pdfProperties.getFontPath()).getInputStream();
                        } catch (java.io.IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                    },
                    pdfProperties.getFontFamily()
            );
            builder.withHtmlContent(xhtml, null);
            builder.toStream(outputStream);
            builder.run();

            byte[] pdfBytes = outputStream.toByteArray();
            if (pdfBytes.length == 0) {
                throw new PdfGenerationException("Generated PDF is empty for template: " + templateName);
            }
            return pdfBytes;
        } catch (PdfGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.error("openhtmltopdf conversion failed for '{}': {}", templateName, e.getMessage(), e);
            throw new PdfGenerationException("Failed to generate PDF binary for '" + templateName + "': " + e.getMessage(), e);
        }
    }
}