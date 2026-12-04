package com.java.fastfood.pdf;

import com.java.fastfood.domain.enums.OrderStatus;
import com.java.fastfood.domain.model.Order;
import com.java.fastfood.domain.model.OrderItem;
import com.java.fastfood.pdf.dto.AdminOrderSummaryPrintDto;
import com.java.fastfood.pdf.dto.AdminOrdersReportPdfDto;
import com.java.fastfood.pdf.dto.OrderInvoicePdfDto;
import com.java.fastfood.pdf.dto.OrderItemPrintDto;
import com.java.fastfood.pdf.dto.OrderReceiptPdfDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class OrderPrintMapper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.forLanguageTag("uk-UA"));
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("uk-UA"));

    private static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("300.00");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal VAT_RATE = new BigDecimal("0.20");

    private final PdfProperties pdfProperties;

    public OrderReceiptPdfDto toReceiptDto(Order order) {
        ZoneId zoneId = resolveZoneId();
        List<OrderItemPrintDto> itemDtos = mapItems(order.getItems());

        BigDecimal subtotal = calculateSubtotal(order.getItems());
        BigDecimal discount = calculateDiscount(subtotal);
        BigDecimal finalTotal = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        int totalQuantity = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();

        return new OrderReceiptPdfDto(
                order.getId(),
                String.format("CHK-%06d", order.getId()),
                translateStatus(order.getStatus()),
                order.getCustomerName(),
                order.getCustomerEmail(),
                formatAddress(order.getDeliveryAddress()),
                Boolean.TRUE.equals(order.getNeedsCutlery()) ? "Потрібні" : "Без приборів",
                formatDateTime(order.getCreatedAt(), zoneId),
                formatDateTime(OffsetDateTime.now(), zoneId),
                zoneId.getId(),
                itemDtos,
                totalQuantity,
                formatMoney(subtotal),
                discount.compareTo(BigDecimal.ZERO) > 0,
                "Знижка 10% (замовлення від 300.00 грн)",
                formatMoney(discount),
                formatMoney(finalTotal)
        );
    }

    public OrderInvoicePdfDto toInvoiceDto(Order order) {
        ZoneId zoneId = resolveZoneId();
        ZonedDateTime issueZoned = order.getCreatedAt().atZoneSameInstant(zoneId);
        List<OrderItemPrintDto> itemDtos = mapItems(order.getItems());

        BigDecimal subtotal = calculateSubtotal(order.getItems());
        BigDecimal discount = calculateDiscount(subtotal);
        BigDecimal grossTotal = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netAmount = grossTotal.divide(BigDecimal.ONE.add(VAT_RATE), 2, RoundingMode.HALF_UP);
        BigDecimal vatAmount = grossTotal.subtract(netAmount).setScale(2, RoundingMode.HALF_UP);

        return new OrderInvoicePdfDto(
                order.getId(),
                String.format("INV-%d-%06d", issueZoned.getYear(), order.getId()),
                DATE_TIME_FORMATTER.format(issueZoned),
                DATE_FORMATTER.format(issueZoned.plusDays(3)),
                zoneId.getId(),
                "ТОВ «ФастФуд Делівері Україна»",
                "ЄДРПОУ 44556677",
                "UA213223130000026007233566001",
                order.getCustomerName(),
                order.getCustomerEmail(),
                formatAddress(order.getDeliveryAddress()),
                itemDtos,
                formatMoney(subtotal),
                formatMoney(discount),
                formatMoney(netAmount),
                formatMoney(vatAmount),
                formatMoney(grossTotal)
        );
    }

    public AdminOrdersReportPdfDto toAdminReportDto(List<Order> orders) {
        ZoneId zoneId = resolveZoneId();
        List<Order> sorted = orders.stream()
                .sorted(Comparator.comparing(Order::getId))
                .toList();

        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalItemsSold = 0;

        List<AdminOrderSummaryPrintDto> rows = new ArrayList<>(sorted.size());
        for (Order order : sorted) {
            BigDecimal subtotal = calculateSubtotal(order.getItems());
            BigDecimal finalTotal = subtotal.subtract(calculateDiscount(subtotal)).setScale(2, RoundingMode.HALF_UP);
            int itemsCount = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();

            grandTotal = grandTotal.add(finalTotal);
            totalItemsSold += itemsCount;

            rows.add(new AdminOrderSummaryPrintDto(
                    order.getId(),
                    formatDateTime(order.getCreatedAt(), zoneId),
                    order.getCustomerName(),
                    translateStatus(order.getStatus()),
                    itemsCount,
                    formatAddress(order.getDeliveryAddress()),
                    formatMoney(finalTotal)
            ));
        }

        return new AdminOrdersReportPdfDto(
                "Адміністративний звіт по замовленнях",
                formatDateTime(OffsetDateTime.now(), zoneId),
                zoneId.getId(),
                rows.size(),
                totalItemsSold,
                formatMoney(grandTotal),
                rows
        );
    }

    private List<OrderItemPrintDto> mapItems(List<OrderItem> items) {
        List<OrderItem> sortedItems = items.stream()
                .sorted(Comparator.comparingInt(OrderItem::getLineNumber))
                .toList();

        List<OrderItemPrintDto> result = new ArrayList<>(sortedItems.size());
        for (int i = 0; i < sortedItems.size(); i++) {
            OrderItem item = sortedItems.get(i);
            BigDecimal lineTotal = item.lineTotal().setScale(2, RoundingMode.HALF_UP);
            result.add(new OrderItemPrintDto(
                    i + 1,
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    formatMoney(item.getUnitPrice()),
                    formatMoney(lineTotal)
            ));
        }
        return result;
    }

    private BigDecimal calculateSubtotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateDiscount(BigDecimal subtotal) {
        if (subtotal.compareTo(DISCOUNT_THRESHOLD) >= 0) {
            return subtotal.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private ZoneId resolveZoneId() {
        return ZoneId.of(pdfProperties.getTimezone());
    }

    private String formatDateTime(OffsetDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) {
            return "—";
        }
        return DATE_TIME_FORMATTER.format(dateTime.atZoneSameInstant(zoneId));
    }

    private String formatAddress(String address) {
        return (address == null || address.isBlank()) ? "Самовивіз" : address;
    }

    private String formatMoney(BigDecimal amount) {
        BigDecimal scaled = (amount == null ? BigDecimal.ZERO : amount).setScale(2, RoundingMode.HALF_UP);
        return scaled.toPlainString() + " грн";
    }

    private String translateStatus(OrderStatus status) {
        if (status == null) {
            return "НЕВІДОМО";
        }
        return switch (status) {
            case PENDING -> "Очікує підтвердження";
            case PLACED -> "Оформлено";
            case CONFIRMED -> "Підтверджено";
            case DECLINED -> "Відхилено";
            case IN_PROCESS -> "Готується";
            case DELIVERY -> "У дорозі";
            case COMPLETED -> "Виконано";
        };
    }
}