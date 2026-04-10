package com.example.campusexpress.controller;

import com.example.campusexpress.common.ApiResponse;
import com.example.campusexpress.model.response.StatisticsResponse;
import com.example.campusexpress.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    public ApiResponse<StatisticsResponse> getStatistics(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        return ApiResponse.success(statsService.getStatistics(authorizationHeader));
    }
}
