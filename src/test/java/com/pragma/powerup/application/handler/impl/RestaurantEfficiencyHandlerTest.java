package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.mapper.IEfficiencyResponseMapper;
import com.pragma.powerup.domain.api.IRestaurantEfficiencyServicePort;
import com.pragma.powerup.domain.model.EfficiencyReportModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEfficiencyHandlerTest {
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OWNER_ID = 10L;

    @Mock
    private IRestaurantEfficiencyServicePort restaurantEfficiencyServicePort;

    @Mock
    private IEfficiencyResponseMapper efficiencyResponseMapper;

    @InjectMocks
    private RestaurantEfficiencyHandler restaurantEfficiencyHandler;

    @Test
    void findRestaurantEfficiencyConvertsTheReportOfTheDomainToTheResponse() {
        EfficiencyReportModel report = new EfficiencyReportModel();
        EfficiencyReportResponseDto expectedResponse = new EfficiencyReportResponseDto();
        when(restaurantEfficiencyServicePort.findRestaurantEfficiency(RESTAURANT_ID, OWNER_ID)).thenReturn(report);
        when(efficiencyResponseMapper.toResponse(report)).thenReturn(expectedResponse);

        EfficiencyReportResponseDto result = restaurantEfficiencyHandler.findRestaurantEfficiency(RESTAURANT_ID,
                OWNER_ID);

        assertSame(expectedResponse, result);
    }
}
