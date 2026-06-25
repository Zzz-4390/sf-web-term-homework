package com.campus.lostfound.controller;

import com.campus.lostfound.common.Result;
import com.campus.lostfound.entity.CampusLocation;
import com.campus.lostfound.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 地点控制器
 */
@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    @Autowired
    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * 地点列表
     */
    @GetMapping
    public Result<List<CampusLocation>> getLocations(@RequestParam(required = false) String keyword) {
        List<CampusLocation> locations = locationService.getLocations(keyword);
        return Result.success(locations);
    }
}
