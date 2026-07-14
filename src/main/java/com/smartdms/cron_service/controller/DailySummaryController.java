package com.smartdms.cron_service.controller;

import com.smartdms.cron_service.dto.DailySummaryResponse;
import com.smartdms.cron_service.model.DailySummary;
import com.smartdms.cron_service.repository.DailySummaryRepository;
import com.smartdms.cron_service.service.DailySummaryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/cron/daily-summary")
public class DailySummaryController {

    private final DailySummaryService service;
    private final DailySummaryRepository repository;

    public DailySummaryController(DailySummaryService service, DailySummaryRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @GetMapping
    public List<DailySummaryResponse> list() {
        return repository.findAllByOrderBySummaryDateDesc().stream()
                .map(DailySummaryResponse::from)
                .toList();
    }

    @GetMapping("/{date}")
    public DailySummaryResponse getByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailySummary summary = repository.findBySummaryDate(date)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No summary for " + date));
        return DailySummaryResponse.from(summary);
    }

    /** Manually (re)run the job for a date — defaults to today. Admin-only; the real schedule runs nightly for yesterday. */
    @PostMapping("/run")
    public ResponseEntity<DailySummaryResponse> runNow(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        DailySummary summary = service.generateForDate(target);
        return ResponseEntity.status(HttpStatus.CREATED).body(DailySummaryResponse.from(summary));
    }
}
