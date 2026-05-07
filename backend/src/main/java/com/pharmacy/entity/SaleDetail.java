package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * Sale Detail Entity
 */
@Data
@TableName("sale_detail")
public class SaleDetail {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long saleId;
    
    private Long medicineId;
    
    private Integer quantity;
    
    private BigDecimal unitPrice;
    
    private BigDecimal subtotal;
    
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
