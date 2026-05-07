package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.dto.PurchaseRequest;
import com.pharmacy.entity.Inventory;
import com.pharmacy.entity.Purchase;
import com.pharmacy.entity.PurchaseDetail;
import com.pharmacy.exception.BusinessException;
import com.pharmacy.mapper.InventoryMapper;
import com.pharmacy.mapper.PurchaseDetailMapper;
import com.pharmacy.mapper.PurchaseMapper;
import com.pharmacy.service.PurchaseService;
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
 * Purchase Service Implementation
 */
@Service
public class PurchaseServiceImpl extends ServiceImpl<PurchaseMapper, Purchase> implements PurchaseService {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseServiceImpl.class);

    @Autowired
    private PurchaseDetailMapper purchaseDetailMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public PageResult<Purchase> getPurchaseList(int page, int size, String orderNo, Long supplierId, Integer status) {
        Page<Purchase> pageResult = baseMapper.selectPurchaseWithDetails(
                new Page<>(page, size), orderNo, supplierId, status);
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(),
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public Purchase getPurchaseById(Long id) {
        Purchase purchase = this.getById(id);
        if (purchase == null) {
            throw new BusinessException("采购单不存在");
        }
        return purchase;
    }

    @Override
    public List<PurchaseDetail> getPurchaseDetails(Long purchaseId) {
        return purchaseDetailMapper.selectDetailsByPurchaseId(purchaseId);
    }

    @Override
    @Transactional
    public void createPurchase(PurchaseRequest request, Long operatorId) {
        // Generate order number
        String orderNo = "PO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        // Calculate total amount
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseRequest.PurchaseItemRequest item : request.getItems()) {
            BigDecimal subtotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
        }
        
        // Create purchase order
        Purchase purchase = new Purchase();
        purchase.setOrderNo(orderNo);
        purchase.setSupplierId(request.getSupplierId());
        purchase.setOperatorId(operatorId);
        purchase.setTotalAmount(totalAmount);
        purchase.setStatus(0); // Pending
        purchase.setRemark(request.getRemark());
        purchase.setPurchaseTime(LocalDateTime.now());
        purchase.setCreateTime(LocalDateTime.now());
        this.save(purchase);
        
        // Create purchase details
        for (PurchaseRequest.PurchaseItemRequest item : request.getItems()) {
            PurchaseDetail detail = new PurchaseDetail();
            detail.setPurchaseId(purchase.getId());
            detail.setMedicineId(item.getMedicineId());
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(item.getUnitPrice());
            detail.setSubtotal(item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())));
            detail.setBatchNo(item.getBatchNo());
            detail.setProductionDate(item.getProductionDate());
            detail.setExpiryDate(item.getExpiryDate());
            purchaseDetailMapper.insert(detail);
        }
        
        logger.info("Purchase order created: {}", orderNo);
    }

    @Override
    @Transactional
    public void confirmPurchase(Long id) {
        Purchase purchase = this.getById(id);
        if (purchase == null) {
            throw new BusinessException("采购单不存在");
        }
        if (purchase.getStatus() != 0) {
            throw new BusinessException("采购单已确认，无法重复操作");
        }
        
        // Get details and update inventory
        List<PurchaseDetail> details = purchaseDetailMapper.selectList(
                new LambdaQueryWrapper<PurchaseDetail>().eq(PurchaseDetail::getPurchaseId, id));
        
        for (PurchaseDetail detail : details) {
            Inventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<Inventory>().eq(Inventory::getMedicineId, detail.getMedicineId()));
            
            if (inventory != null) {
                inventory.setQuantity(inventory.getQuantity() + detail.getQuantity());
                inventory.setLastUpdate(LocalDateTime.now());
                inventoryMapper.updateById(inventory);
            } else {
                inventory = new Inventory();
                inventory.setMedicineId(detail.getMedicineId());
                inventory.setQuantity(detail.getQuantity());
                inventory.setLastUpdate(LocalDateTime.now());
                inventoryMapper.insert(inventory);
            }
        }
        
        // Update purchase status
        purchase.setStatus(1); // Confirmed
        this.updateById(purchase);
        
        logger.info("Purchase order confirmed: {}", purchase.getOrderNo());
    }

    @Override
    @Transactional
    public void cancelPurchase(Long id) {
        Purchase purchase = this.getById(id);
        if (purchase == null) {
            throw new BusinessException("采购单不存在");
        }
        if (purchase.getStatus() != 0) {
            throw new BusinessException("采购单已确认，无法取消");
        }
        
        purchase.setStatus(2); // Cancelled
        this.updateById(purchase);
        
        logger.info("Purchase order cancelled: {}", purchase.getOrderNo());
    }
}
