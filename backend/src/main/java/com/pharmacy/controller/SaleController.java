package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.dto.SaleRequest;
import com.pharmacy.entity.Sale;
import com.pharmacy.entity.SaleDetail;
import com.pharmacy.service.SaleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sale Controller
 */
@RestController
@RequestMapping("/api/sale")
public class SaleController {

    @Autowired
    private SaleService saleService;

    /**
     * Get sale list with pagination
     */
    @GetMapping
    public Result<PageResult<Sale>> getSaleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String status) {
        Integer statusInt = null;
        if (status != null && !status.isEmpty() && !status.equals("undefined") && !status.equals("null")) {
            try {
                statusInt = Integer.parseInt(status);
            } catch (NumberFormatException e) {
                // 忽略无效的status
            }
        }
        PageResult<Sale> result = saleService.getSaleList(page, size, orderNo, statusInt);
        return Result.success(result);
    }

    /**
     * Get sale by ID with details
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getSaleById(@PathVariable Long id) {
        Sale sale = saleService.getSaleById(id);
        List<SaleDetail> details = saleService.getSaleDetails(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("sale", sale);
        result.put("details", details);
        return Result.success(result);
    }

    /**
     * Create sale order
     */
    @PostMapping
    public Result<Void> createSale(HttpServletRequest request,
                                    @Valid @RequestBody SaleRequest saleRequest) {
        Long operatorId = (Long) request.getAttribute("userId");
        saleService.createSale(saleRequest, operatorId);
        return Result.success("销售单创建成功", null);
    }

    /**
     * Confirm sale (subtract from inventory)
     */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirmSale(@PathVariable Long id) {
        saleService.confirmSale(id);
        return Result.success("销售确认成功", null);
    }

    /**
     * Cancel sale
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelSale(@PathVariable Long id) {
        saleService.cancelSale(id);
        return Result.success("销售单已取消", null);
    }
}
