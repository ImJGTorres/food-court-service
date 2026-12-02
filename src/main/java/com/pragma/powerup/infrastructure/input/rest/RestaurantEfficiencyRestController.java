package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.EfficiencyReportResponseDto;
import com.pragma.powerup.application.handler.IRestaurantEfficiencyHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RestaurantEfficiencyRestController {
    private final IRestaurantEfficiencyHandler restaurantEfficiencyHandler;

    @Operation(summary = "Time of every delivered order of my restaurant and ranking of the average time per employee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Delivered orders and ranking, fastest employee first",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = EfficiencyReportResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Only the owner of the restaurant can see its efficiency",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content),
            @ApiResponse(responseCode = "503", description = "Traceability service not available",
                    content = @Content)
    })
    @GetMapping(value = "/restaurants/{restaurantId}/efficiency", produces = "application/json")
    public ResponseEntity<EfficiencyReportResponseDto> findRestaurantEfficiency(@PathVariable Long restaurantId,
                                                                               Authentication authentication) {
        return ResponseEntity.ok(
                restaurantEfficiencyHandler.findRestaurantEfficiency(restaurantId, getUserId(authentication)));
    }

    private Long getUserId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}
