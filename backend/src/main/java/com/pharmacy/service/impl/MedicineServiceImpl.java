package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Inventory;
import com.pharmacy.entity.Medicine;
import com.pharmacy.exception.BusinessException;
import com.pharmacy.mapper.InventoryMapper;
import com.pharmacy.mapper.MedicineMapper;
import com.pharmacy.service.MedicineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Medicine Service Implementation
 */
@Service
public class MedicineServiceImpl extends ServiceImpl<MedicineMapper, Medicine> implements MedicineService {

    private static final Logger logger = LoggerFactory.getLogger(MedicineServiceImpl.class);

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public PageResult<Medicine> getMedicineList(int page, int size, String name, Long categoryId, Integer status) {
        Page<Medicine> pageResult = baseMapper.selectMedicineWithDetails(
                new Page<>(page, size), name, categoryId, status);
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(),
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public List<Medicine> getAllMedicines() {
        return this.list(new LambdaQueryWrapper<Medicine>()
                .eq(Medicine::getStatus, 1)
                .orderByAsc(Medicine::getName));
    }

    @Override
    public Medicine getMedicineById(Long id) {
        Medicine medicine = this.getById(id);
        if (medicine == null) {
            throw new BusinessException("药品不存在");
        }
        
        // Get current stock
        Inventory inventory = inventoryMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getMedicineId, id));
        medicine.setCurrentStock(inventory != null ? inventory.getQuantity() : 0);
        
        return medicine;
    }

    @Override
    @Transactional
    public void createMedicine(Medicine medicine) {
        // Check if code exists
        long count = this.count(new LambdaQueryWrapper<Medicine>()
                .eq(Medicine::getCode, medicine.getCode()));
        if (count > 0) {
            throw new BusinessException("药品编码已存在");
        }
        
        medicine.setStatus(1);
        medicine.setCreateTime(LocalDateTime.now());
        medicine.setUpdateTime(LocalDateTime.now());
        this.save(medicine);
        
        // Initialize inventory
        Inventory inventory = new Inventory();
        inventory.setMedicineId(medicine.getId());
        inventory.setQuantity(0);
        inventory.setLastUpdate(LocalDateTime.now());
        inventoryMapper.insert(inventory);
        
        logger.info("Medicine created: {}", medicine.getName());
    }

    @Override
    public void updateMedicine(Medicine medicine) {
        Medicine existing = this.getById(medicine.getId());
        if (existing == null) {
            throw new BusinessException("药品不存在");
        }
        
        // Check if code exists (excluding current)
        long count = this.count(new LambdaQueryWrapper<Medicine>()
                .eq(Medicine::getCode, medicine.getCode())
                .ne(Medicine::getId, medicine.getId()));
        if (count > 0) {
            throw new BusinessException("药品编码已存在");
        }
        
        medicine.setUpdateTime(LocalDateTime.now());
        this.updateById(medicine);
        logger.info("Medicine updated: {}", medicine.getName());
    }

    @Override
    @Transactional
    public void deleteMedicine(Long id) {
        // Check if has inventory
        Inventory inventory = inventoryMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getMedicineId, id));
        if (inventory != null && inventory.getQuantity() > 0) {
            throw new BusinessException("药品库存不为零，无法删除");
        }
        
        // Delete inventory record
        if (inventory != null) {
            inventoryMapper.deleteById(inventory.getId());
        }
        
        this.removeById(id);
        logger.info("Medicine deleted: {}", id);
    }
}
