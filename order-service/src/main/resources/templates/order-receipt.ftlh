<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Квитанція замовлення #${doc.orderId}</title>
    <style type="text/css">
        <#include "styles/pdf-common.css">
    </style>
</head>
<body>
<div class="header-box">
    <p class="brand-title">FastFood Delivery — Підтвердження замовлення</p>
    <p class="doc-subtitle">Документ № ${doc.documentNumber} (Замовлення #${doc.orderId})</p>
</div>

<table class="meta-table">
    <tr>
        <td class="meta-label">Клієнт:</td>
        <td>${doc.customerName} (${doc.customerEmail})</td>
        <td class="meta-label">Статус:</td>
        <td>${doc.statusLabel}</td>
    </tr>
    <tr>
        <td class="meta-label">Дата створення:</td>
        <td>${doc.createdAtFormatted} (${doc.timezone})</td>
        <td class="meta-label">Прибори:</td>
        <td>${doc.cutleryLabel}</td>
    </tr>
    <tr>
        <td class="meta-label">Адреса доставки:</td>
        <td colspan="3">${doc.deliveryAddress}</td>
    </tr>
</table>

<table class="items-table">
    <thead>
    <tr>
        <th class="text-center" style="width: 7%;">№</th>
        <th style="width: 47%;">Найменування страви</th>
        <th class="text-center" style="width: 12%;">К-сть</th>
        <th class="text-right" style="width: 17%;">Ціна за од.</th>
        <th class="text-right" style="width: 17%;">Сума</th>
    </tr>
    </thead>
    <tbody>
    <#list doc.items as item>
        <tr>
            <td class="text-center">${item.position}</td>
            <td>${item.productName} (ID: ${item.productId})</td>
            <td class="text-center">${item.quantity}</td>
            <td class="text-right">${item.unitPriceFormatted}</td>
            <td class="text-right">${item.lineTotalFormatted}</td>
        </tr>
    </#list>
    </tbody>
</table>

<table class="summary-box">
    <tr>
        <td>Усього позицій (шт.):</td>
        <td class="text-right">${doc.totalItemsCount}</td>
    </tr>
    <tr>
        <td>Проміжний підсумок:</td>
        <td class="text-right">${doc.subtotalFormatted}</td>
    </tr>
    <#if doc.hasDiscount>
        <tr>
            <td>${doc.discountReason}:</td>
            <td class="text-right">-${doc.discountFormatted}</td>
        </tr>
    </#if>
    <tr class="summary-total">
        <td>До сплати:</td>
        <td class="text-right">${doc.finalTotalFormatted}</td>
    </tr>
</table>

<div class="footer-note">
    Сформовано: ${doc.printedAtFormatted} (${doc.timezone}). Дякуємо за замовлення!
</div>
</body>
</html>