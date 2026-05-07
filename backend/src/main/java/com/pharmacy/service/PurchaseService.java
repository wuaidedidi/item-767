package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.dto.PurchaseRequest;
import com.pharmacy.entity.Purchase;
import com.pharmacy.entity.PurchaseDetail;

import java.util.List;

/**
 * Purchase Service Interface
 */
public interface PurchaseService extends IService<Purchase> {
    
    /**
     * Get purchase list with pagination
     */
    PageResult<Purchase> getPurchaseList(int page, int size, String orderNo, Long supplierId, Integer status);
    
    /**
     * Get purchase details
     */
    Purchase getPurchaseById(Long id);
    
    /**
     * Get purchase details by purchase ID
     */
    List<PurchaseDetail> getPurchaseDetails(Long purchaseId);
    
    /**
     * Create purchase order
     */
    void createPurchase(PurchaseRequest request, Long operatorId);
    
    /**
     * Confirm purchase (add to inventory)
     */
    void confirmPurchase(Long id);
    
    /**
     * Cancel purchase
     */
    void cancelPurchase(Long id);
}
