package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.EfficiencyReportModel;

public interface IRestaurantEfficiencyServicePort {

    EfficiencyReportModel findRestaurantEfficiency(Long restaurantId, Long ownerId);
}
