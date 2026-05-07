package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Inventory;

import java.util.List;

/**
 * Inventory Service Interface
 */
public interface InventoryService extends IService<Inventory> {
    
    /**
     * Get inventory list with pagination
     */
    PageResult<Inventory> getInventoryList(int page, int size, String medicineName, Long categoryId);
    
    /**
     * Get low stock warning list
     */
    List<Inventory> getWarningList();
    
    /**
     * Get inventory by medicine ID
     */
    Inventory getByMedicineId(Long medicineId);
}
