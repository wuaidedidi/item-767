package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.entity.Category;

import java.util.List;

/**
 * Category Service Interface
 */
public interface CategoryService extends IService<Category> {
    
    /**
     * Get all enabled categories
     */
    List<Category> getAllCategories();
    
    /**
     * Get category list with pagination
     */
    PageResult<Category> getCategoryList(int page, int size, String name);
    
    /**
     * Create category
     */
    void createCategory(Category category);
    
    /**
     * Update category
     */
    void updateCategory(Category category);
    
    /**
     * Delete category
     */
    void deleteCategory(Long id);
}
