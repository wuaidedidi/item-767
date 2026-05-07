package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.entity.Inventory;
import com.pharmacy.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Inventory Controller
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    /**
     * Get inventory list with pagination
     */
    @GetMapping
    public Result<PageResult<Inventory>> getInventoryList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) String categoryId) {
        Long catId = null;
        if (categoryId != null && !categoryId.isEmpty() && !categoryId.equals("undefined") && !categoryId.equals("null")) {
            try {
                catId = Long.parseLong(categoryId);
            } catch (NumberFormatException e) {
                // 忽略无效的categoryId
            }
        }
        PageResult<Inventory> result = inventoryService.getInventoryList(page, size, medicineName, catId);
        return Result.success(result);
    }

    /**
     * Get low stock warning list
     */
    @GetMapping("/warning")
    public Result<List<Inventory>> getWarningList() {
        List<Inventory> list = inventoryService.getWarningList();
        return Result.success(list);
    }

    /**
     * Get inventory by medicine ID
     */
    @GetMapping("/medicine/{medicineId}")
    public Result<Inventory> getByMedicineId(@PathVariable Long medicineId) {
        Inventory inventory = inventoryService.getByMedicineId(medicineId);
        return Result.success(inventory);
    }
}
