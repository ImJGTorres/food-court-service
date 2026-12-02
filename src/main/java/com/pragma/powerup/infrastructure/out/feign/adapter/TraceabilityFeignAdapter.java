package com.pragma.powerup.infrastructure.out.feign.adapter;

import com.pragma.powerup.domain.exception.TraceabilityServiceUnavailableException;
import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import com.pragma.powerup.domain.model.OrderModel;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.spi.ITraceabilityPort;
import com.pragma.powerup.infrastructure.out.feign.client.ITraceabilityFeignClient;
import com.pragma.powerup.infrastructure.out.feign.dto.EfficiencyReportFeignResponse;
import com.pragma.powerup.infrastructure.out.feign.dto.TraceFeignRequest;
import feign.FeignException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TraceabilityFeignAdapter implements ITraceabilityPort {
    private static final String TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE = "The traceability service is not available";

    private final ITraceabilityFeignClient traceabilityFeignClient;

    @Override
    public void registerStatusChange(OrderModel order, OrderStatus previousStatus) {
        TraceFeignRequest request = new TraceFeignRequest(order.getId(), order.getClientId(),
                order.getRestaurant().getId(), order.getEmployeeId(),
                previousStatus == null ? null : previousStatus.name(), order.getStatus().name());
        try {
            traceabilityFeignClient.registerTrace(request);
        } catch (FeignException exception) {
            throw new TraceabilityServiceUnavailableException(TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }

    @Override
    public EfficiencyReportModel findRestaurantEfficiency(Long restaurantId) {
        try {
            return toModel(traceabilityFeignClient.getRestaurantEfficiency(restaurantId));
        } catch (FeignException exception) {
            throw new TraceabilityServiceUnavailableException(TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }

    private EfficiencyReportModel toModel(EfficiencyReportFeignResponse response) {
        return new EfficiencyReportModel(
                response.getOrders().stream()
                        .map(order -> new OrderEfficiencyModel(order.getOrderId(), order.getEmployeeId(),
                                order.getTotalSeconds()))
                        .toList(),
                response.getRanking().stream()
                        .map(ranking -> new EmployeeRankingModel(ranking.getEmployeeId(),
                                ranking.getAverageSeconds(), ranking.getDeliveredOrders()))
                        .toList());
    }
}
