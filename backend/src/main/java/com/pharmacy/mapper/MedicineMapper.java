package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.entity.Medicine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Medicine Mapper
 */
@Mapper
public interface MedicineMapper extends BaseMapper<Medicine> {
    
    /**
     * Query medicine list with category name and stock
     */
    Page<Medicine> selectMedicineWithDetails(Page<Medicine> page, 
                                               @Param("name") String name,
                                               @Param("categoryId") Long categoryId,
                                               @Param("status") Integer status);
}

