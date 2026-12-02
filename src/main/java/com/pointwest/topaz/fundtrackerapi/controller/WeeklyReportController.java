package com.pointwest.topaz.fundtrackerapi.controller;

import com.pointwest.topaz.fundtrackerapi.model.enums.ReportTriggerSource;
import com.pointwest.topaz.fundtrackerapi.service.GeneratedWeeklyReport;
import com.pointwest.topaz.fundtrackerapi.service.WeeklyReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Generate weekly violation and payment reports")
public class WeeklyReportController {
    private final WeeklyReportService weeklyReportService;

    @PostMapping(value = "/weekly", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(
            summary = "Generate and download this week's report",
            description = "Generates a PDF covering Monday at 00:00 through the time of this request, saves it locally, "
                    + "and records its metadata."
    )
    @ApiResponse(responseCode = "200", description = "Weekly report PDF generated and downloaded")
    public ResponseEntity<byte[]> generateWeeklyReport() {
        GeneratedWeeklyReport report = weeklyReportService.generate(ReportTriggerSource.MANUAL);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + report.fileName() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(report.content().length)
                .body(report.content());
    }
}
