package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.CampusLocation;
import com.campus.lostfound.mapper.LocationMapper;
import com.campus.lostfound.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 地点服务实现类
 */
@Service
public class LocationServiceImpl implements LocationService {

    private final LocationMapper locationMapper;

    @Autowired
    public LocationServiceImpl(LocationMapper locationMapper) {
        this.locationMapper = locationMapper;
    }

    @Override
    public List<CampusLocation> getLocations(String keyword) {
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", keyword);
        return locationMapper.findAll(params);
    }
}
