package com.english.learning.controller;

import com.english.learning.common.Result;
import com.english.learning.dto.DashboardStats;
import com.english.learning.service.DashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public Result<DashboardStats> getStats() {
        return Result.success(dashboardService.getStats());
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(dashboardService.getStatistics());
    }

    @GetMapping("/daily-active")
    public Result<Map<String, Object>> getDailyActive(@RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getDailyActive(days));
    }

    @GetMapping("/level-completion")
    public Result<List<Map<String, Object>>> getLevelCompletion() {
        return Result.success(dashboardService.getLevelCompletion());
    }

    @GetMapping("/score-distribution")
    public Result<Map<String, Object>> getScoreDistribution() {
        return Result.success(dashboardService.getScoreDistribution());
    }

    @GetMapping("/activities")
    public Result<List<Map<String, Object>>> getActivities(@RequestParam(defaultValue = "10") int size) {
        return Result.success(dashboardService.getRecentActivities(size));
    }

    @GetMapping("/checkin-today")
    public Result<Map<String, Object>> getTodayCheckinCount() {
        return Result.success(dashboardService.getTodayCheckinCount());
    }
}
