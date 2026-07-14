package com.smartdms.cron_service.repository;

import com.smartdms.cron_service.model.DailySummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailySummaryRepository extends JpaRepository<DailySummary, Long> {

    Optional<DailySummary> findBySummaryDate(LocalDate summaryDate);

    List<DailySummary> findAllByOrderBySummaryDateDesc();
}
