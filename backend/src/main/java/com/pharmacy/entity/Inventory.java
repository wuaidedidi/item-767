package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Inventory Entity
 */
@Data
@TableName("inventory")
public class Inventory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long medicineId;
    
    private Integer quantity;
    
    private LocalDateTime lastUpdate;
    
    /**
     * Medicine info (not stored)
     */
    @TableField(exist = false)
    private String medicineName;
    
    @TableField(exist = false)
    private String medicineCode;
    
    @TableField(exist = false)
    private String categoryName;
    
    @TableField(exist = false)
    private String specification;
    
    @TableField(exist = false)
    private String unit;
    
    @TableField(exist = false)
    private Integer warningStock;
}
