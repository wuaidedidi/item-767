package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.dto.SaleRequest;
import com.pharmacy.entity.Inventory;
import com.pharmacy.entity.Sale;
import com.pharmacy.entity.SaleDetail;
import com.pharmacy.exception.BusinessException;
import com.pharmacy.mapper.InventoryMapper;
import com.pharmacy.mapper.SaleDetailMapper;
import com.pharmacy.mapper.SaleMapper;
import com.pharmacy.service.SaleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Sale Service Implementation
 */
@Service
public class SaleServiceImpl extends ServiceImpl<SaleMapper, Sale> implements SaleService {

    private static final Logger logger = LoggerFactory.getLogger(SaleServiceImpl.class);

    @Autowired
    private SaleDetailMapper saleDetailMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public PageResult<Sale> getSaleList(int page, int size, String orderNo, Integer status) {
        Page<Sale> pageResult = baseMapper.selectSaleWithDetails(
                new Page<>(page, size), orderNo, status);
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(),
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public Sale getSaleById(Long id) {
        Sale sale = this.getById(id);
        if (sale == null) {
            throw new BusinessException("销售单不存在");
        }
        return sale;
    }

    @Override
    public List<SaleDetail> getSaleDetails(Long saleId) {
        return saleDetailMapper.selectDetailsBySaleId(saleId);
    }

    @Override
    @Transactional
    public void createSale(SaleRequest request, Long operatorId) {
        // Validate stock
        for (SaleRequest.SaleItemRequest item : request.getItems()) {
            Inventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<Inventory>().eq(Inventory::getMedicineId, item.getMedicineId()));
            if (inventory == null || inventory.getQuantity() < item.getQuantity()) {
                throw new BusinessException("药品库存不足，ID: " + item.getMedicineId());
            }
        }
        
        // Generate order number
        String orderNo = "SO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        // Calculate total amount
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleRequest.SaleItemRequest item : request.getItems()) {
            BigDecimal subtotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
        }
        
        // Create sale order
        Sale sale = new Sale();
        sale.setOrderNo(orderNo);
        sale.setOperatorId(operatorId);
        sale.setTotalAmount(totalAmount);
        sale.setStatus(0); // Pending
        sale.setRemark(request.getRemark());
        sale.setSaleTime(LocalDateTime.now());
        sale.setCreateTime(LocalDateTime.now());
        this.save(sale);
        
        // Create sale details
        for (SaleRequest.SaleItemRequest item : request.getItems()) {
            SaleDetail detail = new SaleDetail();
            detail.setSaleId(sale.getId());
            detail.setMedicineId(item.getMedicineId());
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(item.getUnitPrice());
            detail.setSubtotal(item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())));
            saleDetailMapper.insert(detail);
        }
        
        logger.info("Sale order created: {}", orderNo);
    }

    @Override
    @Transactional
    public void confirmSale(Long id) {
        Sale sale = this.getById(id);
        if (sale == null) {
            throw new BusinessException("销售单不存在");
        }
        if (sale.getStatus() != 0) {
            throw new BusinessException("销售单已确认，无法重复操作");
        }
        
        // Get details and update inventory
        List<SaleDetail> details = saleDetailMapper.selectList(
                new LambdaQueryWrapper<SaleDetail>().eq(SaleDetail::getSaleId, id));
        
        for (SaleDetail detail : details) {
            Inventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<Inventory>().eq(Inventory::getMedicineId, detail.getMedicineId()));
            
            if (inventory == null || inventory.getQuantity() < detail.getQuantity()) {
                throw new BusinessException("库存不足");
            }
            
            inventory.setQuantity(inventory.getQuantity() - detail.getQuantity());
            inventory.setLastUpdate(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        }
        
        // Update sale status
        sale.setStatus(1); // Confirmed
        this.updateById(sale);
        
        logger.info("Sale order confirmed: {}", sale.getOrderNo());
    }

    @Override
    @Transactional
    public void cancelSale(Long id) {
        Sale sale = this.getById(id);
        if (sale == null) {
            throw new BusinessException("销售单不存在");
        }
        if (sale.getStatus() != 0) {
            throw new BusinessException("销售单已确认，无法取消");
        }
        
        sale.setStatus(2); // Cancelled
        this.updateById(sale);
        
        logger.info("Sale order cancelled: {}", sale.getOrderNo());
    }
}
