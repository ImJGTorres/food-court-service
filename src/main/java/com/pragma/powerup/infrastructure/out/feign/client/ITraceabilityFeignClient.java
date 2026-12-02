package com.pragma.powerup.infrastructure.out.feign.client;

import com.pragma.powerup.infrastructure.out.feign.dto.EfficiencyReportFeignResponse;
import com.pragma.powerup.infrastructure.out.feign.dto.TraceFeignRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "traceability-service", url = "${traceability-service.url}")
public interface ITraceabilityFeignClient {

    @PostMapping("/api/v1/traces")
    void registerTrace(@RequestBody TraceFeignRequest traceFeignRequest);

    @GetMapping("/api/v1/traces/restaurants/{restaurantId}/efficiency")
    EfficiencyReportFeignResponse getRestaurantEfficiency(@PathVariable("restaurantId") Long restaurantId);
}
