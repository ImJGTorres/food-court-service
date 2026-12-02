package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IRestaurantEfficiencyServicePort;
import com.pragma.powerup.domain.exception.NotRestaurantOwnerException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.RestaurantModel;
import com.pragma.powerup.domain.spi.IRestaurantPersistencePort;
import com.pragma.powerup.domain.spi.ITraceabilityPort;

public class RestaurantEfficiencyUseCase implements IRestaurantEfficiencyServicePort {
    private static final String RESTAURANT_NOT_FOUND_MESSAGE = "The requested restaurant does not exist";
    private static final String NOT_RESTAURANT_OWNER_MESSAGE = "Only the owner of the restaurant can see its efficiency";

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ITraceabilityPort traceabilityPort;

    public RestaurantEfficiencyUseCase(IRestaurantPersistencePort restaurantPersistencePort,
                                       ITraceabilityPort traceabilityPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.traceabilityPort = traceabilityPort;
    }

    @Override
    public EfficiencyReportModel findRestaurantEfficiency(Long restaurantId, Long ownerId) {
        RestaurantModel restaurant = restaurantPersistencePort.findRestaurantById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(RESTAURANT_NOT_FOUND_MESSAGE));
        if (!restaurant.getOwnerId().equals(ownerId)) {
            throw new NotRestaurantOwnerException(NOT_RESTAURANT_OWNER_MESSAGE);
        }
        return traceabilityPort.findRestaurantEfficiency(restaurantId);
    }
}
