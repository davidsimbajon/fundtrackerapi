package com.pointwest.topaz.fundtrackerapi.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.pointwest.topaz.fundtrackerapi.dto.WeeklyReportData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class WeeklyReportPdfService {
    private final TemplateEngine templateEngine;

    public byte[] render(WeeklyReportData report) {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("report", report);
        String html = templateEngine.process("reports/weekly-report", context);

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(output);
            builder.run();
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not render weekly report PDF", exception);
        }
    }
}
