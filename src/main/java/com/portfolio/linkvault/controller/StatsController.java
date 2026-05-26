package com.portfolio.linkvault.controller;

import com.portfolio.linkvault.dto.StatsResponse;
import com.portfolio.linkvault.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Click statistics and analytics")
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/api/links/{id}/stats")
    @Operation(summary = "Get click statistics for a link")
    public ResponseEntity<StatsResponse> getStats(@PathVariable Long id) {
        return ResponseEntity.ok(statsService.getStats(id));
    }
}
