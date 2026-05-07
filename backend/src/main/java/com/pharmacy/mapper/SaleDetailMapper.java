package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pharmacy.entity.SaleDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * Sale Detail Mapper
 */
@Mapper
public interface SaleDetailMapper extends BaseMapper<SaleDetail> {
    
    /**
     * Query details with medicine info
     */
    List<SaleDetail> selectDetailsBySaleId(@Param("saleId") Long saleId);
}
