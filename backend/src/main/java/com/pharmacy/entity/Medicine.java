package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Medicine Entity
 */
@Data
@TableName("medicine")
public class Medicine {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Medicine code (unique)
     */
    private String code;
    
    private String name;
    
    private Long categoryId;
    
    /**
     * Specification (e.g., 500mg*20tablets)
     */
    private String specification;
    
    /**
     * Unit (e.g., box, bottle)
     */
    private String unit;
    
    /**
     * Manufacturer
     */
    private String manufacturer;
    
    /**
     * Purchase price
     */
    private BigDecimal purchasePrice;
    
    /**
     * Sale price
     */
    private BigDecimal salePrice;
    
    /**
     * Warning stock level
     */
    private Integer warningStock;
    
    /**
     * Status: 0-Disabled, 1-Enabled
     */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * Category name (not stored, for display)
     */
    @TableField(exist = false)
    private String categoryName;
    
    /**
     * Current stock (not stored, from inventory)
     */
    @TableField(exist = false)
    private Integer currentStock;
}
