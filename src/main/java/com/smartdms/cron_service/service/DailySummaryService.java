package com.smartdms.cron_service.service;

import com.smartdms.cron_service.model.DailySummary;
import com.smartdms.cron_service.repository.DailySummaryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Service
public class DailySummaryService {

    private final JdbcTemplate jdbcTemplate;
    private final DailySummaryRepository repository;

    public DailySummaryService(JdbcTemplate jdbcTemplate, DailySummaryRepository repository) {
        this.jdbcTemplate = jdbcTemplate;
        this.repository = repository;
    }

    /** Runs daily at 00:05, summarizing the day that just ended. */
    @Scheduled(cron = "0 5 0 * * *")
    public void runDailyJob() {
        generateForDate(LocalDate.now().minusDays(1));
    }

    /** Idempotent: re-running for a date that already has a row updates it rather than duplicating. */
    @Transactional
    public DailySummary generateForDate(LocalDate date) {
        int totalOrders = queryInt(
                "select count(*) from dms.sales_orders where order_date::date = ?", date);
        BigDecimal totalSalesAmount = queryDecimal(
                "select coalesce(sum(total_amount),0) from dms.sales_orders where order_date::date = ?", date);
        int totalDeliveries = queryInt(
                "select count(*) from dms.deliveries where delivery_date = ?", date);
        int completedDeliveries = queryInt(
                "select count(*) from dms.deliveries where delivery_date = ? and status = 'COMPLETED'", date);
        int totalInvoices = queryInt(
                "select count(*) from dms.invoices where invoice_date::date = ?", date);
        BigDecimal totalInvoicedAmount = queryDecimal(
                "select coalesce(sum(total_amount),0) from dms.invoices where invoice_date::date = ?", date);
        BigDecimal totalPaidAmount = queryDecimal(
                "select coalesce(sum(paid_amount),0) from dms.invoices where invoice_date::date = ?", date);

        DailySummary summary = repository.findBySummaryDate(date).orElseGet(DailySummary::new);
        summary.setSummaryDate(date);
        summary.setTotalOrders(totalOrders);
        summary.setTotalSalesAmount(totalSalesAmount);
        summary.setTotalDeliveries(totalDeliveries);
        summary.setCompletedDeliveries(completedDeliveries);
        summary.setTotalInvoices(totalInvoices);
        summary.setTotalInvoicedAmount(totalInvoicedAmount);
        summary.setTotalPaidAmount(totalPaidAmount);
        summary.setGeneratedAt(OffsetDateTime.now());

        return repository.save(summary);
    }

    private int queryInt(String sql, LocalDate date) {
        Integer result = jdbcTemplate.queryForObject(sql, Integer.class, date);
        return result != null ? result : 0;
    }

    private BigDecimal queryDecimal(String sql, LocalDate date) {
        BigDecimal result = jdbcTemplate.queryForObject(sql, BigDecimal.class, date);
        return result != null ? result : BigDecimal.ZERO;
    }
}
