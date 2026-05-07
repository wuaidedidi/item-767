package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pharmacy.entity.PurchaseDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * Purchase Detail Mapper
 */
@Mapper
public interface PurchaseDetailMapper extends BaseMapper<PurchaseDetail> {
    
    /**
     * Query details with medicine info
     */
    List<PurchaseDetail> selectDetailsByPurchaseId(@Param("purchaseId") Long purchaseId);
}
