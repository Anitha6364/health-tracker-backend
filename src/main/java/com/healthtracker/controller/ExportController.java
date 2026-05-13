package com.healthtracker.controller;

import com.healthtracker.service.ExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/metrics.csv")
    public ResponseEntity<byte[]> exportMetrics(@AuthenticationPrincipal UserDetails userDetails) {
        String csv = exportService.exportMetricsCsv(userDetails.getUsername());
        return buildCsvResponse(csv, "metrics.csv");
    }

    @GetMapping("/nutrition.csv")
    public ResponseEntity<byte[]> exportNutrition(@AuthenticationPrincipal UserDetails userDetails) {
        String csv = exportService.exportNutritionCsv(userDetails.getUsername());
        return buildCsvResponse(csv, "nutrition.csv");
    }

    @GetMapping("/mood.csv")
    public ResponseEntity<byte[]> exportMood(@AuthenticationPrincipal UserDetails userDetails) {
        String csv = exportService.exportMoodCsv(userDetails.getUsername());
        return buildCsvResponse(csv, "mood.csv");
    }

    @GetMapping("/full.csv")
    public ResponseEntity<byte[]> exportFull(@AuthenticationPrincipal UserDetails userDetails) {
        String csv = exportService.exportFullCsv(userDetails.getUsername());
        return buildCsvResponse(csv, "health-data-full.csv");
    }

    private ResponseEntity<byte[]> buildCsvResponse(String csv, String filename) {
        byte[] bytes = csv.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        headers.setContentLength(bytes.length);
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
