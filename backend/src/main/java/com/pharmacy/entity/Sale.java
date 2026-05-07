package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Sale Order Entity
 */
@Data
@TableName("sale")
public class Sale {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Order number (unique)
     */
    private String orderNo;
    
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
    
    private LocalDateTime saleTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * Operator name (not stored)
     */
    @TableField(exist = false)
    private String operatorName;
}
