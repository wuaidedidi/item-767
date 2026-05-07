package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Purchase;
import com.pharmacy.entity.Supplier;
import com.pharmacy.exception.BusinessException;
import com.pharmacy.mapper.PurchaseMapper;
import com.pharmacy.mapper.SupplierMapper;
import com.pharmacy.service.SupplierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Supplier Service Implementation
 */
@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    private static final Logger logger = LoggerFactory.getLogger(SupplierServiceImpl.class);

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Override
    public List<Supplier> getAllSuppliers() {
        return this.list(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getStatus, 1)
                .orderByAsc(Supplier::getName));
    }

    @Override
    public PageResult<Supplier> getSupplierList(int page, int size, String name) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Supplier::getName, name);
        }
        wrapper.orderByDesc(Supplier::getCreateTime);
        
        Page<Supplier> pageResult = this.page(new Page<>(page, size), wrapper);
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(),
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public void createSupplier(Supplier supplier) {
        // Check if name exists
        long count = this.count(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getName, supplier.getName()));
        if (count > 0) {
            throw new BusinessException("供应商名称已存在");
        }
        
        supplier.setStatus(1);
        supplier.setCreateTime(LocalDateTime.now());
        this.save(supplier);
        logger.info("Supplier created: {}", supplier.getName());
    }

    @Override
    public void updateSupplier(Supplier supplier) {
        Supplier existing = this.getById(supplier.getId());
        if (existing == null) {
            throw new BusinessException("供应商不存在");
        }
        
        // Check if name exists (excluding current)
        long count = this.count(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getName, supplier.getName())
                .ne(Supplier::getId, supplier.getId()));
        if (count > 0) {
            throw new BusinessException("供应商名称已存在");
        }
        
        this.updateById(supplier);
        logger.info("Supplier updated: {}", supplier.getName());
    }

    @Override
    public void deleteSupplier(Long id) {
        // Check if supplier is in use
        long count = purchaseMapper.selectCount(new LambdaQueryWrapper<Purchase>()
                .eq(Purchase::getSupplierId, id));
        if (count > 0) {
            throw new BusinessException("供应商已有采购记录，无法删除");
        }
        
        this.removeById(id);
        logger.info("Supplier deleted: {}", id);
    }
}
