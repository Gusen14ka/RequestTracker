package org.example.requesttracker.controller.web;

import org.example.requesttracker.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reports")
public class ReportWebController {

    private final ReportService reportService;

    public ReportWebController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("statusCounts", reportService.countByStatus());
        model.addAttribute("overdueCount", reportService.countOverdue());
        model.addAttribute("doneByExecutor", reportService.countDoneByExecutor());
        return "reports/dashboard";
    }
}
