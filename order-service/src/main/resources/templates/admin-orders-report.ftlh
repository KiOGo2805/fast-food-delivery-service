<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>${report.reportTitle}</title>
    <style type="text/css">
        <#include "styles/pdf-common.css">
    </style>
</head>
<body>
<div class="header-box">
    <p class="brand-title">${report.reportTitle}</p>
    <p class="doc-subtitle">Дата формування: ${report.generatedAtFormatted} (${report.timezone})</p>
</div>

<table class="meta-table">
    <tr>
        <td class="meta-label">Кількість замовлень:</td>
        <td>${report.totalOrdersCount}</td>
        <td class="meta-label">Продано позицій:</td>
        <td>${report.totalItemsSold}</td>
        <td class="meta-label">Загальна виручка:</td>
        <td><strong>${report.grandTotalFormatted}</strong></td>
    </tr>
</table>

<table class="items-table">
    <thead>
    <tr>
        <th class="text-center" style="width: 8%;">ID</th>
        <th style="width: 18%;">Дата (${report.timezone})</th>
        <th style="width: 15%;">Клієнт</th>
        <th style="width: 18%;">Статус</th>
        <th class="text-center" style="width: 9%;">Позицій</th>
        <th style="width: 18%;">Адреса</th>
        <th class="text-right" style="width: 14%;">Підсумок</th>
    </tr>
    </thead>
    <tbody>
    <#list report.orders as row>
        <tr>
            <td class="text-center">#${row.orderId}</td>
            <td>${row.createdAtFormatted}</td>
            <td>${row.customerName}</td>
            <td>${row.statusLabel}</td>
            <td class="text-center">${row.itemsCount}</td>
            <td>${row.deliveryAddress}</td>
            <td class="text-right">${row.totalAmountFormatted}</td>
        </tr>
    </#list>
    </tbody>
</table>

<div class="footer-note">
    Кінець звіту. Заголовок таблиці автоматично повторюється на кожній сторінці.
</div>
</body>
</html>