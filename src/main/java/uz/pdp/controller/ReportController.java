package uz.pdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.dto.MonthSummary;
import uz.pdp.dto.MonthlyReportResponse;
import uz.pdp.service.ReportService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** Oylik aylanma bo'limi: GET /api/reports/months?year=2026 (year berilmasa - joriy yil) */
    @GetMapping("/months")
    public ResponseEntity<List<MonthSummary>> months(@RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(reportService.months(year == null ? LocalDate.now().getYear() : year));
    }

    /** Oyni bosganda to'liq hisobot: GET /api/reports/monthly?year=2026&month=11 */
    @GetMapping("/monthly")
    public ResponseEntity<MonthlyReportResponse> monthly(@RequestParam(required = false) Integer year,
                                                         @RequestParam(required = false) Integer month) {
        LocalDate now = LocalDate.now();
        return ResponseEntity.ok(reportService.monthly(
                year == null ? now.getYear() : year,
                month == null ? now.getMonthValue() : month));
    }
}
