package com.smartdms.cron_service.dto;

import com.smartdms.cron_service.model.DailySummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record DailySummaryResponse(
        Long id,
        LocalDate summaryDate,
        int totalOrders,
        BigDecimal totalSalesAmount,
        int totalDeliveries,
        int completedDeliveries,
        int totalInvoices,
        BigDecimal totalInvoicedAmount,
        BigDecimal totalPaidAmount,
        OffsetDateTime generatedAt
) {
    public static DailySummaryResponse from(DailySummary s) {
        return new DailySummaryResponse(
                s.getId(), s.getSummaryDate(), s.getTotalOrders(), s.getTotalSalesAmount(),
                s.getTotalDeliveries(), s.getCompletedDeliveries(), s.getTotalInvoices(),
                s.getTotalInvoicedAmount(), s.getTotalPaidAmount(), s.getGeneratedAt());
    }
}
