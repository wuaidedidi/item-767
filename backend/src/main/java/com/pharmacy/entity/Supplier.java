package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Supplier Entity
 */
@Data
@TableName("supplier")
public class Supplier {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String contactPerson;
    
    private String phone;
    
    private String address;
    
    /**
     * Status: 0-Disabled, 1-Enabled
     */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
