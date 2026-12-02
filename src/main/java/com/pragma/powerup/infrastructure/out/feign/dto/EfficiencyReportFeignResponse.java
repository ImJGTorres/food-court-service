package com.pragma.powerup.infrastructure.out.feign.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EfficiencyReportFeignResponse {
    private List<OrderEfficiencyFeignResponse> orders;
    private List<EmployeeRankingFeignResponse> ranking;
}
