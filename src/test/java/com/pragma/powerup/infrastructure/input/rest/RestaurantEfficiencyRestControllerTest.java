package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.handler.IRestaurantEfficiencyHandler;
import com.pragma.powerup.domain.exception.NotRestaurantOwnerException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.domain.exception.TraceabilityServiceUnavailableException;
import com.pragma.powerup.infrastructure.exceptionhandler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestaurantEfficiencyRestControllerTest {
    private static final String EFFICIENCY_URL = "/api/v1/restaurants/1/efficiency";
    private static final Long TOKEN_OWNER_ID = 10L;

    @Mock
    private IRestaurantEfficiencyHandler restaurantEfficiencyHandler;

    @InjectMocks
    private RestaurantEfficiencyRestController restaurantEfficiencyRestController;

    private MockMvc mockMvc;
    private Authentication ownerAuthentication;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(restaurantEfficiencyRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        ownerAuthentication = new UsernamePasswordAuthenticationToken(TOKEN_OWNER_ID, null, List.of());
    }

    @Test
    void findRestaurantEfficiencyReturns200WithTheOrdersAndTheRankingUsingTheOwnerOfTheToken() throws Exception {
        when(restaurantEfficiencyHandler.findRestaurantEfficiency(1L, TOKEN_OWNER_ID))
                .thenReturn(new EfficiencyReportResponseDto(
                        List.of(new OrderEfficiencyResponseDto(7L, 24L, 600L)),
                        List.of(new EmployeeRankingResponseDto(24L, 600L, 1))));

        mockMvc.perform(get(EFFICIENCY_URL).principal(ownerAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[0].orderId").value(7))
                .andExpect(jsonPath("$.orders[0].totalSeconds").value(600))
                .andExpect(jsonPath("$.ranking[0].employeeId").value(24))
                .andExpect(jsonPath("$.ranking[0].averageSeconds").value(600))
                .andExpect(jsonPath("$.ranking[0].deliveredOrders").value(1));
    }

    @Test
    void findRestaurantEfficiencyOfARestaurantThatDoesNotExistReturns404() throws Exception {
        when(restaurantEfficiencyHandler.findRestaurantEfficiency(1L, TOKEN_OWNER_ID))
                .thenThrow(new RestaurantNotFoundException("The requested restaurant does not exist"));

        mockMvc.perform(get(EFFICIENCY_URL).principal(ownerAuthentication))
                .andExpect(status().isNotFound());
    }

    @Test
    void findRestaurantEfficiencyOfARestaurantOfAnotherOwnerReturns403() throws Exception {
        when(restaurantEfficiencyHandler.findRestaurantEfficiency(1L, TOKEN_OWNER_ID))
                .thenThrow(new NotRestaurantOwnerException("Only the owner of the restaurant can see its efficiency"));

        mockMvc.perform(get(EFFICIENCY_URL).principal(ownerAuthentication))
                .andExpect(status().isForbidden());
    }

    @Test
    void findRestaurantEfficiencyWhenTraceabilityIsDownReturns503() throws Exception {
        when(restaurantEfficiencyHandler.findRestaurantEfficiency(1L, TOKEN_OWNER_ID))
                .thenThrow(new TraceabilityServiceUnavailableException("The traceability service is not available"));

        mockMvc.perform(get(EFFICIENCY_URL).principal(ownerAuthentication))
                .andExpect(status().isServiceUnavailable());
    }
}
