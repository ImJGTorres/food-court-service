package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.handler.IRestaurantEfficiencyHandler;
import com.pragma.powerup.application.mapper.IEfficiencyResponseMapper;
import com.pragma.powerup.domain.api.IRestaurantEfficiencyServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantEfficiencyHandler implements IRestaurantEfficiencyHandler {

    private final IRestaurantEfficiencyServicePort restaurantEfficiencyServicePort;
    private final IEfficiencyResponseMapper efficiencyResponseMapper;

    @Override
    public EfficiencyReportResponseDto findRestaurantEfficiency(Long restaurantId, Long ownerId) {
        return efficiencyResponseMapper.toResponse(
                restaurantEfficiencyServicePort.findRestaurantEfficiency(restaurantId, ownerId));
    }
}
