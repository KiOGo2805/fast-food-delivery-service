<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Рахунок-фактура ${doc.invoiceNumber}</title>
    <style type="text/css">
        <#include "styles/pdf-common.css">
    </style>
</head>
<body>
<div class="header-box">
    <p class="brand-title">РАХУНОК-ФАКТУРА № ${doc.invoiceNumber}</p>
    <p class="doc-subtitle">Від ${doc.issueDateFormatted} (${doc.timezone}) • Дійсний до ${doc.validUntilFormatted}</p>
</div>

<table class="meta-table">
    <tr>
        <td class="meta-label">Постачальник:</td>
        <td colspan="3">${doc.supplierName}, ${doc.supplierCode}, IBAN: ${doc.supplierIban}</td>
    </tr>
    <tr>
        <td class="meta-label">Платник:</td>
        <td>${doc.customerName} (${doc.customerEmail})</td>
        <td class="meta-label">Замовлення №:</td>
        <td>#${doc.orderId}</td>
    </tr>
    <tr>
        <td class="meta-label">Місце доставки:</td>
        <td colspan="3">${doc.deliveryAddress}</td>
    </tr>
</table>

<table class="items-table">
    <thead>
    <tr>
        <th class="text-center" style="width: 7%;">№</th>
        <th style="width: 47%;">Товар / послуга</th>
        <th class="text-center" style="width: 12%;">К-сть</th>
        <th class="text-right" style="width: 17%;">Ціна з ПДВ</th>
        <th class="text-right" style="width: 17%;">Всього</th>
    </tr>
    </thead>
    <tbody>
    <#list doc.items as item>
        <tr>
            <td class="text-center">${item.position}</td>
            <td>${item.productName}</td>
            <td class="text-center">${item.quantity}</td>
            <td class="text-right">${item.unitPriceFormatted}</td>
            <td class="text-right">${item.lineTotalFormatted}</td>
        </tr>
    </#list>
    </tbody>
</table>

<table class="summary-box">
    <tr>
        <td>Сума без знижки:</td>
        <td class="text-right">${doc.subtotalFormatted}</td>
    </tr>
    <tr>
        <td>Знижка:</td>
        <td class="text-right">-${doc.discountFormatted}</td>
    </tr>
    <tr>
        <td>База оподаткування (без ПДВ):</td>
        <td class="text-right">${doc.netAmountFormatted}</td>
    </tr>
    <tr>
        <td>ПДВ (20%):</td>
        <td class="text-right">${doc.vatAmountFormatted}</td>
    </tr>
    <tr class="summary-total">
        <td>Всього до оплати з ПДВ:</td>
        <td class="text-right">${doc.grossTotalFormatted}</td>
    </tr>
</table>

<div class="footer-note">
    Офіційний первинний розрахунковий документ. Зберігається в архіві системи для забезпечення ідемпотентності видачі.
</div>
</body>
</html>