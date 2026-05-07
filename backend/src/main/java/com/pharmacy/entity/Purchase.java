package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Purchase Order Entity
 */
@Data
@TableName("purchase")
public class Purchase {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Order number (unique)
     */
    private String orderNo;
    
    private Long supplierId;
    
    /**
     * Operator user ID
     */
    private Long operatorId;
    
    private BigDecimal totalAmount;
    
    /**
     * Status: 0-Pending, 1-Confirmed, 2-Cancelled
     */
    private Integer status;
    
    private String remark;
    
    private LocalDateTime purchaseTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * Supplier name (not stored)
     */
    @TableField(exist = false)
    private String supplierName;
    
    /**
     * Operator name (not stored)
     */
    @TableField(exist = false)
    private String operatorName;
}
