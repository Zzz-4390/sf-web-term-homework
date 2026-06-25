package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.mapper.CategoryMapper;
import com.campus.lostfound.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Autowired
    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<ItemCategory> getAllCategories() {
        return categoryMapper.findAll();
    }
}
