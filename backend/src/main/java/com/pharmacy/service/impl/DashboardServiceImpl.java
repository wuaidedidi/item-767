package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pharmacy.entity.*;
import com.pharmacy.mapper.*;
import com.pharmacy.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Dashboard Service Implementation
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private SaleMapper saleMapper;

    @Autowired
    private SaleDetailMapper saleDetailMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Medicine count
        long medicineCount = medicineMapper.selectCount(new LambdaQueryWrapper<Medicine>()
                .eq(Medicine::getStatus, 1));
        stats.put("medicineCount", medicineCount);
        
        // Supplier count
        long supplierCount = supplierMapper.selectCount(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getStatus, 1));
        stats.put("supplierCount", supplierCount);
        
        // Today's purchase amount
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        
        List<Purchase> todayPurchases = purchaseMapper.selectList(new LambdaQueryWrapper<Purchase>()
                .eq(Purchase::getStatus, 1)
                .ge(Purchase::getPurchaseTime, todayStart)
                .lt(Purchase::getPurchaseTime, todayEnd));
        BigDecimal todayPurchaseAmount = todayPurchases.stream()
                .map(Purchase::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todayPurchaseAmount", todayPurchaseAmount);
        
        // Today's sale amount
        List<Sale> todaySales = saleMapper.selectList(new LambdaQueryWrapper<Sale>()
                .eq(Sale::getStatus, 1)
                .ge(Sale::getSaleTime, todayStart)
                .lt(Sale::getSaleTime, todayEnd));
        BigDecimal todaySaleAmount = todaySales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todaySaleAmount", todaySaleAmount);
        
        // Low stock warning count
        List<Inventory> warningList = inventoryMapper.selectWarningInventory();
        stats.put("warningCount", warningList.size());
        
        // Total inventory value
        List<Inventory> allInventory = inventoryMapper.selectList(null);
        stats.put("totalInventoryItems", allInventory.stream().mapToInt(Inventory::getQuantity).sum());
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getPurchaseTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            
            List<Purchase> purchases = purchaseMapper.selectList(new LambdaQueryWrapper<Purchase>()
                    .eq(Purchase::getStatus, 1)
                    .ge(Purchase::getPurchaseTime, start)
                    .lt(Purchase::getPurchaseTime, end));
            
            BigDecimal amount = purchases.stream()
                    .map(Purchase::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.format(formatter));
            item.put("amount", amount);
            trend.add(item);
        }
        
        return trend;
    }

    @Override
    public List<Map<String, Object>> getSaleTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            
            List<Sale> sales = saleMapper.selectList(new LambdaQueryWrapper<Sale>()
                    .eq(Sale::getStatus, 1)
                    .ge(Sale::getSaleTime, start)
                    .lt(Sale::getSaleTime, end));
            
            BigDecimal amount = sales.stream()
                    .map(Sale::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.format(formatter));
            item.put("amount", amount);
            trend.add(item);
        }
        
        return trend;
    }

    @Override
    public List<Map<String, Object>> getTopMedicines() {
        // Get sales from last 30 days
        LocalDateTime startDate = LocalDate.now().minusDays(30).atStartOfDay();
        
        List<Sale> recentSales = saleMapper.selectList(new LambdaQueryWrapper<Sale>()
                .eq(Sale::getStatus, 1)
                .ge(Sale::getSaleTime, startDate));
        
        // Aggregate by medicine
        Map<Long, Integer> medicineQuantityMap = new HashMap<>();
        for (Sale sale : recentSales) {
            List<SaleDetail> details = saleDetailMapper.selectList(
                    new LambdaQueryWrapper<SaleDetail>().eq(SaleDetail::getSaleId, sale.getId()));
            for (SaleDetail detail : details) {
                medicineQuantityMap.merge(detail.getMedicineId(), detail.getQuantity(), Integer::sum);
            }
        }
        
        // Sort and get top 10
        List<Map.Entry<Long, Integer>> sortedEntries = new ArrayList<>(medicineQuantityMap.entrySet());
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        
        List<Map<String, Object>> result = new ArrayList<>();
        int count = 0;
        for (Map.Entry<Long, Integer> entry : sortedEntries) {
            if (count >= 10) break;
            
            Medicine medicine = medicineMapper.selectById(entry.getKey());
            if (medicine != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", medicine.getName());
                item.put("quantity", entry.getValue());
                result.add(item);
                count++;
            }
        }
        
        return result;
    }
}
