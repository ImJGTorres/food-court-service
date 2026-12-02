package com.pragma.powerup.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EfficiencyReportResponseDto {
    private List<OrderEfficiencyResponseDto> orders;
    private List<EmployeeRankingResponseDto> ranking;
}
