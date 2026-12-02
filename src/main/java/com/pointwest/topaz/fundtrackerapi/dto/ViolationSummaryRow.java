package com.pointwest.topaz.fundtrackerapi.dto;

import com.pointwest.topaz.fundtrackerapi.model.enums.Pod;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ViolationSummaryRow {
    private final Long memberId;
    private final String memberName;
    private final Pod pod;
    private final String violationType;
    private final Long count;
    private final Double totalAmount;
}
