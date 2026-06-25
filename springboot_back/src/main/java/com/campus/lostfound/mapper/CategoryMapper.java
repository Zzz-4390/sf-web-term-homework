package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.ItemCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类Mapper接口
 */
@Mapper
public interface CategoryMapper {

    /**
     * 查询所有启用的分类
     */
    List<ItemCategory> findAll();

    /**
     * 根据ID查询
     */
    ItemCategory findById(@Param("id") Long id);
}
