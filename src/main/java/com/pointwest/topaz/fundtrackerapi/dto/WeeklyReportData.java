package com.pointwest.topaz.fundtrackerapi.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class WeeklyReportData {
    private final LocalDateTime periodStart;
    private final LocalDateTime periodEnd;
    private final Long violationCount;
    private final BigDecimal violationTotal;
    private final Long paymentCount;
    private final BigDecimal paymentTotal;
    private final List<ViolationSummaryRow> violations;
    private final List<PaymentSummaryRow> payments;
}
