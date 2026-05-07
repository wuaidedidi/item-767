package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.entity.Medicine;
import com.pharmacy.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Medicine Controller
 */
@RestController
@RequestMapping("/api/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    /**
     * Get all enabled medicines
     */
    @GetMapping("/all")
    public Result<List<Medicine>> getAllMedicines() {
        List<Medicine> medicines = medicineService.getAllMedicines();
        return Result.success(medicines);
    }

    /**
     * Get medicine list with pagination
     */
    @GetMapping
    public Result<PageResult<Medicine>> getMedicineList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        PageResult<Medicine> result = medicineService.getMedicineList(page, size, name, categoryId, status);
        return Result.success(result);
    }

    /**
     * Get medicine by ID
     */
    @GetMapping("/{id}")
    public Result<Medicine> getMedicineById(@PathVariable Long id) {
        Medicine medicine = medicineService.getMedicineById(id);
        return Result.success(medicine);
    }

    /**
     * Create medicine
     */
    @PostMapping
    public Result<Void> createMedicine(@RequestBody Medicine medicine) {
        medicineService.createMedicine(medicine);
        return Result.success("药品添加成功", null);
    }

    /**
     * Update medicine
     */
    @PutMapping("/{id}")
    public Result<Void> updateMedicine(@PathVariable Long id, @RequestBody Medicine medicine) {
        medicine.setId(id);
        medicineService.updateMedicine(medicine);
        return Result.success("药品更新成功", null);
    }

    /**
     * Delete medicine
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return Result.success("药品删除成功", null);
    }
}
