package com.java.fastfood.pdf;

import com.java.fastfood.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderDocumentController {

    private final OrderDocumentService documentService;

    @GetMapping(value = "/orders/{id}/receipt.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadOrderReceipt(
            @PathVariable Integer id,
            @AuthenticationPrincipal CurrentUser user) {
        OrderDocumentService.GeneratedPdf pdf =
                documentService.generateReceiptPdf(id, user.username(), user.hasRole("ADMIN"));
        return buildPdfResponse(pdf);
    }

    @GetMapping(value = "/orders/{id}/invoice.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadOrderInvoice(
            @PathVariable Integer id,
            @AuthenticationPrincipal CurrentUser user) {
        OrderDocumentService.GeneratedPdf pdf =
                documentService.getOrCreateInvoicePdf(id, user.username(), user.hasRole("ADMIN"));
        return buildPdfResponse(pdf);
    }

    @GetMapping(value = "/admin/orders/report/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadAdminOrdersReportPdf() {
        OrderDocumentService.GeneratedPdf pdf = documentService.generateAdminOrdersReportPdf();
        return buildPdfResponse(pdf);
    }

    @GetMapping(value = "/admin/orders/export/csv", produces = "text/csv; charset=UTF-8")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StreamingResponseBody> exportOrdersCsv() {
        StreamingResponseBody stream = documentService::streamOrdersCsv;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("orders-export.csv", StandardCharsets.UTF_8).build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(stream);
    }

    private ResponseEntity<byte[]> buildPdfResponse(OrderDocumentService.GeneratedPdf pdf) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment().filename(pdf.fileName(), StandardCharsets.UTF_8).build()
        );
        headers.add("X-Document-Source", pdf.fromStorage() ? "STORAGE" : "GENERATED");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf.content());
    }
}