package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.entity.Sale;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Sale Mapper
 */
@Mapper
public interface SaleMapper extends BaseMapper<Sale> {
    
    /**
     * Query sale list with operator name
     */
    Page<Sale> selectSaleWithDetails(Page<Sale> page,
                                       @Param("orderNo") String orderNo,
                                       @Param("status") Integer status);
}

