package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.OrderModel;
import com.pragma.powerup.domain.model.OrderStatus;

public interface ITraceabilityPort {

    void registerStatusChange(OrderModel order, OrderStatus previousStatus);

    EfficiencyReportModel findRestaurantEfficiency(Long restaurantId);
}
