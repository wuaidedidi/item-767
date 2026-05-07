package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.entity.Purchase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Purchase Mapper
 */
@Mapper
public interface PurchaseMapper extends BaseMapper<Purchase> {
    
    /**
     * Query purchase list with supplier and operator names
     */
    Page<Purchase> selectPurchaseWithDetails(Page<Purchase> page,
                                               @Param("orderNo") String orderNo,
                                               @Param("supplierId") Long supplierId,
                                               @Param("status") Integer status);
}

