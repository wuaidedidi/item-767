package com.pharmacy.controller;

import com.pharmacy.common.Result;
import com.pharmacy.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Dashboard Controller
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * Get dashboard statistics
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = dashboardService.getStats();
        return Result.success(stats);
    }

    /**
     * Get purchase trend (last 7 days)
     */
    @GetMapping("/purchase-trend")
    public Result<List<Map<String, Object>>> getPurchaseTrend() {
        List<Map<String, Object>> trend = dashboardService.getPurchaseTrend();
        return Result.success(trend);
    }

    /**
     * Get sale trend (last 7 days)
     */
    @GetMapping("/sale-trend")
    public Result<List<Map<String, Object>>> getSaleTrend() {
        List<Map<String, Object>> trend = dashboardService.getSaleTrend();
        return Result.success(trend);
    }

    /**
     * Get top selling medicines
     */
    @GetMapping("/top-medicines")
    public Result<List<Map<String, Object>>> getTopMedicines() {
        List<Map<String, Object>> list = dashboardService.getTopMedicines();
        return Result.success(list);
    }
}
