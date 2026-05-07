package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.dto.SaleRequest;
import com.pharmacy.entity.Sale;
import com.pharmacy.entity.SaleDetail;

import java.util.List;

/**
 * Sale Service Interface
 */
public interface SaleService extends IService<Sale> {
    
    /**
     * Get sale list with pagination
     */
    PageResult<Sale> getSaleList(int page, int size, String orderNo, Integer status);
    
    /**
     * Get sale by ID
     */
    Sale getSaleById(Long id);
    
    /**
     * Get sale details
     */
    List<SaleDetail> getSaleDetails(Long saleId);
    
    /**
     * Create sale order
     */
    void createSale(SaleRequest request, Long operatorId);
    
    /**
     * Confirm sale (subtract from inventory)
     */
    void confirmSale(Long id);
    
    /**
     * Cancel sale
     */
    void cancelSale(Long id);
}
