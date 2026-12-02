package com.pragma.powerup.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EfficiencyReportModel {
    private List<OrderEfficiencyModel> orders;
    private List<EmployeeRankingModel> ranking;
}
