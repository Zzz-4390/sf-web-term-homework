package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.ItemStatusLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物品状态流转日志Mapper接口
 */
@Mapper
public interface StatusLogMapper {

    /**
     * 插入状态日志
     */
    int insert(ItemStatusLog log);
}
