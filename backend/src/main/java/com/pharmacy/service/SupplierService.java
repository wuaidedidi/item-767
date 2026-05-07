package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Supplier;

import java.util.List;

/**
 * Supplier Service Interface
 */
public interface SupplierService extends IService<Supplier> {
    
    /**
     * Get all enabled suppliers
     */
    List<Supplier> getAllSuppliers();
    
    /**
     * Get supplier list with pagination
     */
    PageResult<Supplier> getSupplierList(int page, int size, String name);
    
    /**
     * Create supplier
     */
    void createSupplier(Supplier supplier);
    
    /**
     * Update supplier
     */
    void updateSupplier(Supplier supplier);
    
    /**
     * Delete supplier
     */
    void deleteSupplier(Long id);
}
