package com.java.fastfood.pdf;

import com.java.fastfood.domain.model.Order;
import com.java.fastfood.domain.model.OrderItem;
import com.java.fastfood.exception.OrderNotFoundException;
import com.java.fastfood.pdf.dto.AdminOrdersReportPdfDto;
import com.java.fastfood.pdf.dto.OrderInvoicePdfDto;
import com.java.fastfood.pdf.dto.OrderReceiptPdfDto;
import com.java.fastfood.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDocumentService {

    private static final String DOCUMENT_TYPE_INVOICE = "INVOICE";
    private static final int CSV_BATCH_SIZE = 200;

    private final OrderRepository orderRepository;
    private final OrderPdfDocumentRepository pdfDocumentRepository;
    private final OrderPrintMapper orderPrintMapper;
    private final PdfRenderService pdfRenderService;
    private final PdfProperties pdfProperties;

    public record GeneratedPdf(byte[] content, String fileName, boolean fromStorage) {
    }

    @Transactional(readOnly = true)
    public GeneratedPdf generateReceiptPdf(Integer orderId, String requestingUsername, boolean isAdmin) {
        Order order = loadAuthorizedOrder(orderId, requestingUsername, isAdmin);
        OrderReceiptPdfDto dto = orderPrintMapper.toReceiptDto(order);
        byte[] pdfBytes = pdfRenderService.renderPdf("order-receipt.ftlh", Map.of("doc", dto));
        return new GeneratedPdf(pdfBytes, "order-" + orderId + "-receipt.pdf", false);
    }

    @Transactional
    public GeneratedPdf getOrCreateInvoicePdf(Integer orderId, String requestingUsername, boolean isAdmin) {
        Order order = loadAuthorizedOrder(orderId, requestingUsername, isAdmin);

        Optional<OrderPdfDocument> existing =
                pdfDocumentRepository.findByOrderIdAndDocumentType(orderId, DOCUMENT_TYPE_INVOICE);
        if (existing.isPresent()) {
            OrderPdfDocument stored = existing.get();
            log.info("Returning stored INVOICE PDF for order #{} from database (generatedAt={}, sha256={})",
                    orderId, stored.getGeneratedAt(), stored.getContentSha256());
            return new GeneratedPdf(stored.getPdfContent(), stored.getFileName(), true);
        }

        OrderInvoicePdfDto dto = orderPrintMapper.toInvoiceDto(order);
        byte[] pdfBytes = pdfRenderService.renderPdf("order-invoice.ftlh", Map.of("doc", dto));
        String fileName = "order-" + orderId + "-invoice.pdf";
        String sha256 = sha256Hex(pdfBytes);

        try {
            OrderPdfDocument saved = pdfDocumentRepository.saveAndFlush(
                    new OrderPdfDocument(orderId, DOCUMENT_TYPE_INVOICE, fileName, sha256, pdfBytes)
            );
            log.info("Generated and persisted new INVOICE PDF for order #{} (id={}, sha256={})",
                    orderId, saved.getId(), sha256);
            return new GeneratedPdf(saved.getPdfContent(), saved.getFileName(), false);
        } catch (DataIntegrityViolationException ex) {
            OrderPdfDocument concurrent = pdfDocumentRepository
                    .findByOrderIdAndDocumentType(orderId, DOCUMENT_TYPE_INVOICE)
                    .orElseThrow(() -> ex);
            return new GeneratedPdf(concurrent.getPdfContent(), concurrent.getFileName(), true);
        }
    }

    @Transactional(readOnly = true)
    public GeneratedPdf generateAdminOrdersReportPdf() {
        List<Order> orders = orderRepository.findAllWithItems();
        int maxRecords = pdfProperties.getAdminReport().getMaxRecords();
        if (orders.size() > maxRecords) {
            throw new PdfReportLimitExceededException(orders.size(), maxRecords);
        }

        AdminOrdersReportPdfDto reportDto = orderPrintMapper.toAdminReportDto(orders);
        byte[] pdfBytes = pdfRenderService.renderPdf("admin-orders-report.ftlh", Map.of("report", reportDto));
        return new GeneratedPdf(pdfBytes, "admin-orders-report.pdf", false);
    }

    @Transactional(readOnly = true)
    public void streamOrdersCsv(OutputStream outputStream) throws IOException {
        ZoneId zoneId = ZoneId.of(pdfProperties.getTimezone());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // UTF-8 BOM для коректного відкриття кирилиці в Microsoft Excel
        outputStream.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        writer.write("id,created_at,customer_name,customer_email,status,delivery_address,needs_cutlery,total_amount,items");
        writer.newLine();

        int pageNumber = 0;
        Page<Order> page;
        do {
            page = orderRepository.findAll(PageRequest.of(pageNumber, CSV_BATCH_SIZE, Sort.by("id").ascending()));
            for (Order order : page.getContent()) {
                String createdAt = order.getCreatedAt() == null
                        ? ""
                        : formatter.format(order.getCreatedAt().atZoneSameInstant(zoneId));
                String itemsSummary = order.getItems().stream()
                        .map(OrderDocumentService::formatCsvItem)
                        .collect(Collectors.joining("; "));

                writer.write(String.join(",",
                        csvEscape(String.valueOf(order.getId())),
                        csvEscape(createdAt),
                        csvEscape(order.getCustomerName()),
                        csvEscape(order.getCustomerEmail()),
                        csvEscape(order.getStatus() == null ? "" : order.getStatus().name()),
                        csvEscape(order.getDeliveryAddress()),
                        csvEscape(String.valueOf(Boolean.TRUE.equals(order.getNeedsCutlery()))),
                        csvEscape(order.getTotalAmount() == null ? "0.00" : order.getTotalAmount().toPlainString()),
                        csvEscape(itemsSummary)
                ));
                writer.newLine();
            }
            writer.flush();
            pageNumber++;
        } while (page.hasNext());
    }

    private Order loadAuthorizedOrder(Integer orderId, String requestingUsername, boolean isAdmin) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (!isAdmin && !order.getCustomerName().equals(requestingUsername)) {
            throw new AccessDeniedException("You do not have permission to access documents for this order");
        }
        return order;
    }

    private static String formatCsvItem(OrderItem item) {
        return item.getProductName() + " x" + item.getQuantity() + " (" + item.getUnitPrice() + ")";
    }

    private static String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }

    private static String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}