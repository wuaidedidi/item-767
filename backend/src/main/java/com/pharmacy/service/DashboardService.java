package com.pharmacy.service;

import java.util.List;
import java.util.Map;

/**
 * Dashboard Service Interface
 */
public interface DashboardService {
    
    /**
     * Get dashboard statistics
     */
    Map<String, Object> getStats();
    
    /**
     * Get purchase trend (last 7 days)
     */
    List<Map<String, Object>> getPurchaseTrend();
    
    /**
     * Get sale trend (last 7 days)
     */
    List<Map<String, Object>> getSaleTrend();
    
    /**
     * Get top selling medicines
     */
    List<Map<String, Object>> getTopMedicines();
}
