package com.pointwest.topaz.fundtrackerapi.service;

import com.pointwest.topaz.fundtrackerapi.dto.GeneratedWeeklyReport;
import com.pointwest.topaz.fundtrackerapi.dto.PaymentSummaryRow;
import com.pointwest.topaz.fundtrackerapi.dto.ViolationSummaryRow;
import com.pointwest.topaz.fundtrackerapi.dto.WeeklyReportData;
import com.pointwest.topaz.fundtrackerapi.model.WeeklyReport;
import com.pointwest.topaz.fundtrackerapi.model.enums.ReportTriggerSource;
import com.pointwest.topaz.fundtrackerapi.repository.PaymentRecordRepository;
import com.pointwest.topaz.fundtrackerapi.repository.ViolationRecordRepository;
import com.pointwest.topaz.fundtrackerapi.repository.WeeklyReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WeeklyReportService {
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ViolationRecordRepository violationRecordRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final WeeklyReportRepository weeklyReportRepository;
    private final WeeklyReportPdfService weeklyReportPdfService;
    private final Clock reportingClock;

    @Value("${app.reporting.directory:weekly-reports}")
    private String reportDirectory;

    public GeneratedWeeklyReport generate(ReportTriggerSource triggerSource) {
        LocalDateTime end = LocalDateTime.now(reportingClock);
        LocalDateTime start = end.toLocalDate()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay();

        List<ViolationSummaryRow> violations =
                violationRecordRepository.summarizeByMemberAndType(start, end);
        List<PaymentSummaryRow> payments =
                paymentRecordRepository.summarizeByMemberAndMode(start, end);

        WeeklyReportData report = new WeeklyReportData(
                start,
                end,
                violations.stream().mapToLong(ViolationSummaryRow::getCount).sum(),
                total(violations.stream().map(ViolationSummaryRow::getTotalAmount).toList()),
                payments.stream().mapToLong(PaymentSummaryRow::getCount).sum(),
                total(payments.stream().map(PaymentSummaryRow::getTotalAmount).toList()),
                violations,
                payments);
        byte[] content = weeklyReportPdfService.render(report);
        String fileName = "weekly-report-" + start.toLocalDate().format(FILE_DATE)
                + "-" + triggerSource.name().toLowerCase(Locale.ROOT)
                + "-" + UUID.randomUUID() + ".pdf";
        Path directory = Path.of(reportDirectory).toAbsolutePath().normalize();
        Path file = directory.resolve(fileName);

        try {
            Files.createDirectories(directory);
            Files.write(file, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw new IllegalStateException("Could not save weekly report PDF to " + file, exception);
        }

        try {
            WeeklyReport savedReport = weeklyReportRepository.save(WeeklyReport.builder()
                    .fileName(fileName)
                    .periodStart(start)
                    .periodEnd(end)
                    .generatedAt(LocalDateTime.now(reportingClock))
                    .triggerSource(triggerSource)
                    .fileSizeBytes(content.length)
                    .build());
            return new GeneratedWeeklyReport(savedReport.getId(), fileName, content);
        } catch (RuntimeException exception) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    private BigDecimal total(List<Double> amounts) {
        return amounts.stream()
                .map(amount -> BigDecimal.valueOf(amount == null ? 0.0 : amount))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
