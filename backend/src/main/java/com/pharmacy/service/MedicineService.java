package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Medicine;

import java.util.List;

/**
 * Medicine Service Interface
 */
public interface MedicineService extends IService<Medicine> {
    
    /**
     * Get medicine list with pagination and filters
     */
    PageResult<Medicine> getMedicineList(int page, int size, String name, Long categoryId, Integer status);
    
    /**
     * Get all enabled medicines
     */
    List<Medicine> getAllMedicines();
    
    /**
     * Get medicine by ID with details
     */
    Medicine getMedicineById(Long id);
    
    /**
     * Create medicine
     */
    void createMedicine(Medicine medicine);
    
    /**
     * Update medicine
     */
    void updateMedicine(Medicine medicine);
    
    /**
     * Delete medicine
     */
    void deleteMedicine(Long id);
}
