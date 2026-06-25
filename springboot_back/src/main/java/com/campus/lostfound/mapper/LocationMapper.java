package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.CampusLocation;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 地点Mapper接口
 */
@Mapper
public interface LocationMapper {

    /**
     * 查询地点列表，支持keyword模糊搜索
     */
    List<CampusLocation> findAll(Map<String, Object> params);
}
