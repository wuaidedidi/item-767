package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Purchase Detail Entity
 */
@Data
@TableName("purchase_detail")
public class PurchaseDetail {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long purchaseId;
    
    private Long medicineId;
    
    private Integer quantity;
    
    private BigDecimal unitPrice;
    
    private BigDecimal subtotal;
    
    /**
     * Batch number
     */
    private String batchNo;
    
    private LocalDate productionDate;
    
    private LocalDate expiryDate;
    
    /**
     * Medicine name (not stored)
     */
    @TableField(exist = false)
    private String medicineName;
    
    /**
     * Medicine code (not stored)
     */
    @TableField(exist = false)
    private String medicineCode;
    
    /**
     * Medicine unit (not stored)
     */
    @TableField(exist = false)
    private String medicineUnit;
}
