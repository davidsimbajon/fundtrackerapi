package com.pointwest.topaz.fundtrackerapi.service;

import com.pointwest.topaz.fundtrackerapi.dto.GeneratedWeeklyReport;
import com.pointwest.topaz.fundtrackerapi.model.enums.ReportTriggerSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeeklyReportScheduler {
    private final WeeklyReportService weeklyReportService;

    @Value("${app.reporting.time-zone:Asia/Manila}")
    private String timeZone;

    @Scheduled(
            cron = "${app.reporting.weekly-cron:0 0 14 * * FRI}",
            zone = "${app.reporting.time-zone:Asia/Manila}"
    )
    public void generateWeeklyReport() {
        try {
            GeneratedWeeklyReport report = weeklyReportService.generate(ReportTriggerSource.SCHEDULED);
            log.info("Generated scheduled weekly report {} (id={}) in timezone {}",
                    report.fileName(), report.reportId(), timeZone);
        } catch (RuntimeException exception) {
            log.error("Failed to generate scheduled weekly report", exception);
            throw exception;
        }
    }
}
