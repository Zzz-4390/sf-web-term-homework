package com.campus.lostfound.service;

import com.campus.lostfound.entity.CampusLocation;

import java.util.List;

/**
 * 地点服务接口
 */
public interface LocationService {

    /**
     * 获取地点列表
     *
     * @param keyword 搜索关键词
     * @return 地点列表
     */
    List<CampusLocation> getLocations(String keyword);
}
