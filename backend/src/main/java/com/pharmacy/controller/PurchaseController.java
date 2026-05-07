package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.dto.PurchaseRequest;
import com.pharmacy.entity.Purchase;
import com.pharmacy.entity.PurchaseDetail;
import com.pharmacy.service.PurchaseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Purchase Controller
 */
@RestController
@RequestMapping("/api/purchase")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    /**
     * Get purchase list with pagination
     */
    @GetMapping
    public Result<PageResult<Purchase>> getPurchaseList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String status) {
        Integer statusInt = null;
        if (status != null && !status.isEmpty() && !status.equals("undefined") && !status.equals("null")) {
            try {
                statusInt = Integer.parseInt(status);
            } catch (NumberFormatException e) {
                // 忽略无效的status
            }
        }
        PageResult<Purchase> result = purchaseService.getPurchaseList(page, size, orderNo, supplierId, statusInt);
        return Result.success(result);
    }

    /**
     * Get purchase by ID with details
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getPurchaseById(@PathVariable Long id) {
        Purchase purchase = purchaseService.getPurchaseById(id);
        List<PurchaseDetail> details = purchaseService.getPurchaseDetails(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("purchase", purchase);
        result.put("details", details);
        return Result.success(result);
    }

    /**
     * Create purchase order
     */
    @PostMapping
    public Result<Void> createPurchase(HttpServletRequest request, 
                                        @Valid @RequestBody PurchaseRequest purchaseRequest) {
        Long operatorId = (Long) request.getAttribute("userId");
        purchaseService.createPurchase(purchaseRequest, operatorId);
        return Result.success("采购单创建成功", null);
    }

    /**
     * Confirm purchase (add to inventory)
     */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirmPurchase(@PathVariable Long id) {
        purchaseService.confirmPurchase(id);
        return Result.success("采购确认成功", null);
    }

    /**
     * Cancel purchase
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelPurchase(@PathVariable Long id) {
        purchaseService.cancelPurchase(id);
        return Result.success("采购单已取消", null);
    }
}
