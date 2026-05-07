package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Inventory;
import com.pharmacy.mapper.InventoryMapper;
import com.pharmacy.service.InventoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Inventory Service Implementation
 */
@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Override
    public PageResult<Inventory> getInventoryList(int page, int size, String medicineName, Long categoryId) {
        Page<Inventory> pageResult = baseMapper.selectInventoryWithDetails(
                new Page<>(page, size), medicineName, categoryId);
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(),
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public List<Inventory> getWarningList() {
        return baseMapper.selectWarningInventory();
    }

    @Override
    public Inventory getByMedicineId(Long medicineId) {
        return this.getOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getMedicineId, medicineId));
    }
}
