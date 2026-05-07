package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Category;
import com.pharmacy.entity.Medicine;
import com.pharmacy.exception.BusinessException;
import com.pharmacy.mapper.CategoryMapper;
import com.pharmacy.mapper.MedicineMapper;
import com.pharmacy.service.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Category Service Implementation
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);

    @Autowired
    private MedicineMapper medicineMapper;

    @Override
    public List<Category> getAllCategories() {
        return this.list(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getId));
    }

    @Override
    public PageResult<Category> getCategoryList(int page, int size, String name) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Category::getName, name);
        }
        wrapper.orderByDesc(Category::getCreateTime);
        
        Page<Category> pageResult = this.page(new Page<>(page, size), wrapper);
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(),
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public void createCategory(Category category) {
        // Check if name exists
        long count = this.count(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, category.getName()));
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }
        
        category.setStatus(1);
        category.setCreateTime(LocalDateTime.now());
        this.save(category);
        logger.info("Category created: {}", category.getName());
    }

    @Override
    public void updateCategory(Category category) {
        Category existing = this.getById(category.getId());
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        
        // Check if name exists (excluding current)
        long count = this.count(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, category.getName())
                .ne(Category::getId, category.getId()));
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }
        
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        if (category.getStatus() != null) {
            existing.setStatus(category.getStatus());
        }
        this.updateById(existing);
        logger.info("Category updated: {}", category.getName());
    }

    @Override
    public void deleteCategory(Long id) {
        // Check if category is in use
        long count = medicineMapper.selectCount(new LambdaQueryWrapper<Medicine>()
                .eq(Medicine::getCategoryId, id));
        if (count > 0) {
            throw new BusinessException("分类已被使用，无法删除");
        }
        
        this.removeById(id);
        logger.info("Category deleted: {}", id);
    }
}
