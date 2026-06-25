package com.campus.lostfound.service;

import com.campus.lostfound.entity.ItemCategory;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有分类
     *
     * @return 分类列表
     */
    List<ItemCategory> getAllCategories();
}
