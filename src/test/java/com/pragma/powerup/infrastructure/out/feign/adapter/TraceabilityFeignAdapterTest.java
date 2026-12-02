package com.pragma.powerup.infrastructure.out.feign.adapter;

import com.pragma.powerup.domain.exception.TraceabilityServiceUnavailableException;
import com.pragma.powerup.domain.model.EfficiencyReportModel;
import com.pragma.powerup.domain.model.OrderModel;
import com.pragma.powerup.domain.model.OrderStatus;
import com.pragma.powerup.domain.model.RestaurantModel;
import com.pragma.powerup.infrastructure.out.feign.client.ITraceabilityFeignClient;
import com.pragma.powerup.infrastructure.out.feign.dto.EfficiencyReportFeignResponse;
import com.pragma.powerup.infrastructure.out.feign.dto.EmployeeRankingFeignResponse;
import com.pragma.powerup.infrastructure.out.feign.dto.OrderEfficiencyFeignResponse;
import com.pragma.powerup.infrastructure.out.feign.dto.TraceFeignRequest;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityFeignAdapterTest {

    @Mock
    private ITraceabilityFeignClient traceabilityFeignClient;

    @InjectMocks
    private TraceabilityFeignAdapter traceabilityFeignAdapter;

    private Request buildRequest() {
        return Request.create(Request.HttpMethod.POST, "/api/v1/traces",
                Collections.emptyMap(), null, StandardCharsets.UTF_8);
    }

    private OrderModel buildOrder(OrderStatus status, Long employeeId) {
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(1L);
        OrderModel order = new OrderModel();
        order.setId(7L);
        order.setClientId(21L);
        order.setRestaurant(restaurant);
        order.setEmployeeId(employeeId);
        order.setStatus(status);
        return order;
    }

    @Test
    void registerStatusChangeSendsTheDataOfTheOrderAndBothStatuses() {
        traceabilityFeignAdapter.registerStatusChange(buildOrder(OrderStatus.IN_PREPARATION, 24L),
                OrderStatus.PENDING);

        ArgumentCaptor<TraceFeignRequest> requestCaptor = ArgumentCaptor.forClass(TraceFeignRequest.class);
        verify(traceabilityFeignClient).registerTrace(requestCaptor.capture());
        TraceFeignRequest request = requestCaptor.getValue();
        assertAll(
                () -> assertEquals(7L, request.getOrderId()),
                () -> assertEquals(21L, request.getClientId()),
                () -> assertEquals(1L, request.getRestaurantId()),
                () -> assertEquals(24L, request.getEmployeeId()),
                () -> assertEquals("PENDING", request.getPreviousStatus()),
                () -> assertEquals("IN_PREPARATION", request.getNewStatus())
        );
    }

    @Test
    void registerStatusChangeOfANewOrderSendsNoPreviousStatusAndNoEmployee() {
        traceabilityFeignAdapter.registerStatusChange(buildOrder(OrderStatus.PENDING, null), null);

        ArgumentCaptor<TraceFeignRequest> requestCaptor = ArgumentCaptor.forClass(TraceFeignRequest.class);
        verify(traceabilityFeignClient).registerTrace(requestCaptor.capture());
        assertAll(
                () -> assertNull(requestCaptor.getValue().getPreviousStatus()),
                () -> assertNull(requestCaptor.getValue().getEmployeeId()),
                () -> assertEquals("PENDING", requestCaptor.getValue().getNewStatus())
        );
    }

    @Test
    void registerStatusChangeWhenTheTraceabilityServiceFailsThrowsTraceabilityServiceUnavailableException() {
        doThrow(new FeignException.InternalServerError("error", buildRequest(), null, Collections.emptyMap()))
                .when(traceabilityFeignClient).registerTrace(any(TraceFeignRequest.class));

        TraceabilityServiceUnavailableException exception = assertThrows(TraceabilityServiceUnavailableException.class,
                () -> traceabilityFeignAdapter.registerStatusChange(buildOrder(OrderStatus.PENDING, null), null));

        assertEquals("The traceability service is not available", exception.getMessage());
    }

    @Test
    void registerStatusChangeWhenTheTraceabilityServiceRejectsTheTokenThrowsTraceabilityServiceUnavailableException() {
        doThrow(new FeignException.Forbidden("forbidden", buildRequest(), null, Collections.emptyMap()))
                .when(traceabilityFeignClient).registerTrace(any(TraceFeignRequest.class));

        assertThrows(TraceabilityServiceUnavailableException.class,
                () -> traceabilityFeignAdapter.registerStatusChange(buildOrder(OrderStatus.PENDING, null), null));
    }

    @Test
    void findRestaurantEfficiencyConvertsTheResponseOfTraceabilityToTheModelsOfTheDomain() {
        when(traceabilityFeignClient.getRestaurantEfficiency(1L)).thenReturn(new EfficiencyReportFeignResponse(
                List.of(new OrderEfficiencyFeignResponse(7L, 24L, 600L)),
                List.of(new EmployeeRankingFeignResponse(24L, 600L, 1))));

        EfficiencyReportModel report = traceabilityFeignAdapter.findRestaurantEfficiency(1L);

        assertAll(
                () -> assertEquals(7L, report.getOrders().get(0).getOrderId()),
                () -> assertEquals(24L, report.getOrders().get(0).getEmployeeId()),
                () -> assertEquals(600L, report.getOrders().get(0).getTotalSeconds()),
                () -> assertEquals(24L, report.getRanking().get(0).getEmployeeId()),
                () -> assertEquals(600L, report.getRanking().get(0).getAverageSeconds()),
                () -> assertEquals(1, report.getRanking().get(0).getDeliveredOrders())
        );
    }

    @Test
    void findRestaurantEfficiencyWhenTheTraceabilityServiceFailsThrowsTraceabilityServiceUnavailableException() {
        when(traceabilityFeignClient.getRestaurantEfficiency(1L)).thenThrow(
                new FeignException.InternalServerError("error", buildRequest(), null, Collections.emptyMap()));

        TraceabilityServiceUnavailableException exception = assertThrows(TraceabilityServiceUnavailableException.class,
                () -> traceabilityFeignAdapter.findRestaurantEfficiency(1L));

        assertEquals("The traceability service is not available", exception.getMessage());
    }
}
