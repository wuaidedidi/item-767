package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Inventory Mapper
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
    
    /**
     * Query inventory with medicine details
     */
    Page<Inventory> selectInventoryWithDetails(Page<Inventory> page,
                                                 @Param("medicineName") String medicineName,
                                                 @Param("categoryId") Long categoryId);
    
    /**
     * Query low stock items
     */
    List<Inventory> selectWarningInventory();
}

