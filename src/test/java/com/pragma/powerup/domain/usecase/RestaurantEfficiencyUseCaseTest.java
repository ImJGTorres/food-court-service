package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.NotRestaurantOwnerException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.domain.exception.TraceabilityServiceUnavailableException;
import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.RestaurantModel;
import com.pragma.powerup.domain.spi.IRestaurantPersistencePort;
import com.pragma.powerup.domain.spi.ITraceabilityPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEfficiencyUseCaseTest {
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OWNER_ID = 10L;
    private static final Long OTHER_OWNER_ID = 11L;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private ITraceabilityPort traceabilityPort;

    @InjectMocks
    private RestaurantEfficiencyUseCase restaurantEfficiencyUseCase;

    private RestaurantModel buildRestaurantOwnedBy(Long ownerId) {
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(RESTAURANT_ID);
        restaurant.setOwnerId(ownerId);
        return restaurant;
    }

    @Test
    void findRestaurantEfficiencyOfTheOwnersRestaurantReturnsTheReportOfTraceability() {
        EfficiencyReportModel expectedReport = new EfficiencyReportModel();
        when(restaurantPersistencePort.findRestaurantById(RESTAURANT_ID))
                .thenReturn(Optional.of(buildRestaurantOwnedBy(OWNER_ID)));
        when(traceabilityPort.findRestaurantEfficiency(RESTAURANT_ID)).thenReturn(expectedReport);

        EfficiencyReportModel result = restaurantEfficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID, OWNER_ID);

        assertSame(expectedReport, result);
    }

    @Test
    void findRestaurantEfficiencyOfARestaurantThatDoesNotExistThrowsRestaurantNotFoundException() {
        when(restaurantPersistencePort.findRestaurantById(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(RestaurantNotFoundException.class,
                () -> restaurantEfficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID, OWNER_ID));

        assertEquals("The requested restaurant does not exist", exception.getMessage());
        verifyNoInteractions(traceabilityPort);
    }

    @Test
    void findRestaurantEfficiencyOfARestaurantOfAnotherOwnerThrowsNotRestaurantOwnerException() {
        when(restaurantPersistencePort.findRestaurantById(RESTAURANT_ID))
                .thenReturn(Optional.of(buildRestaurantOwnedBy(OTHER_OWNER_ID)));

        NotRestaurantOwnerException exception = assertThrows(NotRestaurantOwnerException.class,
                () -> restaurantEfficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID, OWNER_ID));

        assertEquals("Only the owner of the restaurant can see its efficiency", exception.getMessage());
        verifyNoInteractions(traceabilityPort);
    }

    @Test
    void findRestaurantEfficiencyWhenTraceabilityIsDownPropagatesTheException() {
        when(restaurantPersistencePort.findRestaurantById(RESTAURANT_ID))
                .thenReturn(Optional.of(buildRestaurantOwnedBy(OWNER_ID)));
        when(traceabilityPort.findRestaurantEfficiency(RESTAURANT_ID))
                .thenThrow(new TraceabilityServiceUnavailableException("The traceability service is not available"));

        assertThrows(TraceabilityServiceUnavailableException.class,
                () -> restaurantEfficiencyUseCase.findRestaurantEfficiency(RESTAURANT_ID, OWNER_ID));
    }
}
