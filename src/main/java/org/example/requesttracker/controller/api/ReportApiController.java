package org.example.requesttracker.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Отчёты")
public class ReportApiController {

    private final ReportService reportService;

    public ReportApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Количество заявок по каждому статусу")
    @GetMapping("/status-counts")
    public Map<RequestStatus, Long> statusCounts() {
        return reportService.countByStatus();
    }

    @Operation(summary = "Количество просроченных заявок")
    @GetMapping("/overdue-count")
    public Map<String, Long> overdueCount() {
        return Map.of("overdue", reportService.countOverdue());
    }

    @Operation(summary = "Количество выполненных заявок по исполнителям")
    @GetMapping("/done-by-executor")
    public Map<String, Long> doneByExecutor() {
        return reportService.countDoneByExecutor();
    }
}
