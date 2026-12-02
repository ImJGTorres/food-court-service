package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;

public interface IRestaurantEfficiencyHandler {
    EfficiencyReportResponseDto findRestaurantEfficiency(Long restaurantId, Long ownerId);
}
