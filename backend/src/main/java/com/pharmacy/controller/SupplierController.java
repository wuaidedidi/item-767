package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.entity.Supplier;
import com.pharmacy.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Supplier Controller
 */
@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    /**
     * Get all enabled suppliers
     */
    @GetMapping("/all")
    public Result<List<Supplier>> getAllSuppliers() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        return Result.success(suppliers);
    }

    /**
     * Get supplier list with pagination
     */
    @GetMapping
    public Result<PageResult<Supplier>> getSupplierList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name) {
        PageResult<Supplier> result = supplierService.getSupplierList(page, size, name);
        return Result.success(result);
    }

    /**
     * Get supplier by ID
     */
    @GetMapping("/{id}")
    public Result<Supplier> getSupplierById(@PathVariable Long id) {
        Supplier supplier = supplierService.getById(id);
        return Result.success(supplier);
    }

    /**
     * Create supplier
     */
    @PostMapping
    public Result<Void> createSupplier(@RequestBody Supplier supplier) {
        supplierService.createSupplier(supplier);
        return Result.success("供应商添加成功", null);
    }

    /**
     * Update supplier
     */
    @PutMapping("/{id}")
    public Result<Void> updateSupplier(@PathVariable Long id, @RequestBody Supplier supplier) {
        supplier.setId(id);
        supplierService.updateSupplier(supplier);
        return Result.success("供应商更新成功", null);
    }

    /**
     * Delete supplier
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return Result.success("供应商删除成功", null);
    }
}
