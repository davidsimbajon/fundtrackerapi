package com.pointwest.topaz.fundtrackerapi.service;

import com.pointwest.topaz.fundtrackerapi.dto.PaymentSummaryRow;
import com.pointwest.topaz.fundtrackerapi.dto.ViolationSummaryRow;
import com.pointwest.topaz.fundtrackerapi.dto.WeeklyReportData;
import com.pointwest.topaz.fundtrackerapi.model.enums.ModeOfPayment;
import com.pointwest.topaz.fundtrackerapi.model.enums.Pod;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class WeeklyReportPdfServiceTest {

    @Test
    void rendersPdfWhenThereIsNoWeeklyActivity() {
        byte[] pdf = render(new WeeklyReportData(
                LocalDateTime.of(2026, 11, 23, 0, 0),
                LocalDateTime.of(2026, 11, 27, 14, 0),
                0L,
                BigDecimal.ZERO,
                0L,
                BigDecimal.ZERO,
                List.of(),
                List.of()));

        assertPdf(pdf);
    }

    @Test
    void rendersPdfWithGroupedViolationAndPaymentRows() {
        byte[] pdf = render(new WeeklyReportData(
                LocalDateTime.of(2026, 11, 23, 0, 0),
                LocalDateTime.of(2026, 11, 27, 14, 0),
                1L,
                BigDecimal.valueOf(50),
                1L,
                BigDecimal.valueOf(25),
                List.of(new ViolationSummaryRow(1L, "Test Member", Pod.EASY_BIZ, "Late poll", 1L, 50.0)),
                List.of(new PaymentSummaryRow(1L, "Test Member", Pod.EASY_BIZ, ModeOfPayment.GCASH, 1L, 25.0))));

        assertPdf(pdf);
    }

    private byte[] render(WeeklyReportData report) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");

        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(resolver);
        WeeklyReportPdfService service = new WeeklyReportPdfService(templateEngine);
        return service.render(report);
    }

    private void assertPdf(byte[] pdf) {
        assertTrue(new String(pdf, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }
}
