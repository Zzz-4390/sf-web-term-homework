package com.campus.lostfound.controller;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.common.Result;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 失物招领物品控制器
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    @Autowired
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * 分页查询物品
     */
    @GetMapping
    public Result<PageResult<Map<String, Object>>> selectItemPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer itemType,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String locationId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long ownerId) {

        Map<String, Object> params = new java.util.HashMap<>();
        params.put("keyword", keyword);
        params.put("itemType", itemType);
        params.put("categoryId", categoryId);
        params.put("locationId", locationId);
        params.put("status", status);
        params.put("ownerId", ownerId);

        PageResult<Map<String, Object>> pageResult = itemService.selectItemPage(pageNum, pageSize, params);
        return Result.success(pageResult);
    }

    /**
     * 物品详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> selectItemDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> detail = itemService.selectItemDetail(id, userId);
        // 增加浏览次数
        itemService.incrementViewCount(id);
        return Result.success(detail);
    }

    /**
     * 发布物品（登录）
     */
    @PostMapping
    public Result<String> publishItem(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        LostFoundItem item = new LostFoundItem();
        item.setTitle((String) requestBody.get("title"));
        item.setItemType((Integer) requestBody.get("itemType"));
        item.setCategoryId((String) requestBody.get("categoryId"));
        item.setLocationId((String) requestBody.get("locationId"));
        item.setItemName((String) requestBody.get("itemName"));
        item.setColor((String) requestBody.get("color"));
        item.setBrand((String) requestBody.get("brand"));
        item.setFeatureDesc((String) requestBody.get("featureDesc"));
        if (requestBody.get("occurTime") != null) {
            item.setOccurTime(parseDateTime((String) requestBody.get("occurTime")));
        }
        item.setContactName((String) requestBody.get("contactName"));
        item.setContactPhone((String) requestBody.get("contactPhone"));
        if (requestBody.get("expireTime") != null) {
            item.setExpireTime(parseDateTime((String) requestBody.get("expireTime")));
        }

        @SuppressWarnings("unchecked")
        List<String> imageUrls = (List<String>) requestBody.get("imageUrls");

        itemService.publishItem(item, imageUrls, userId);
        return Result.success("发布成功");
    }

    /**
     * 修改物品
     */
    @PutMapping("/{id}")
    public Result<String> updateItem(@PathVariable Long id, @RequestBody Map<String, Object> requestBody,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        LostFoundItem item = new LostFoundItem();
        item.setId(id);
        if (requestBody.get("title") != null) item.setTitle((String) requestBody.get("title"));
        if (requestBody.get("itemType") != null) item.setItemType((Integer) requestBody.get("itemType"));
        if (requestBody.get("itemName") != null) item.setItemName((String) requestBody.get("itemName"));
        if (requestBody.get("categoryId") != null) item.setCategoryId((String) requestBody.get("categoryId"));
        if (requestBody.get("locationId") != null) item.setLocationId((String) requestBody.get("locationId"));
        if (requestBody.get("color") != null) item.setColor((String) requestBody.get("color"));
        if (requestBody.get("brand") != null) item.setBrand((String) requestBody.get("brand"));
        if (requestBody.get("featureDesc") != null) item.setFeatureDesc((String) requestBody.get("featureDesc"));
        if (requestBody.get("contactName") != null) item.setContactName((String) requestBody.get("contactName"));
        if (requestBody.get("contactPhone") != null) item.setContactPhone((String) requestBody.get("contactPhone"));
        if (requestBody.get("occurTime") != null) {
            item.setOccurTime(parseDateTime((String) requestBody.get("occurTime")));
        }
        if (requestBody.get("expireTime") != null) {
            item.setExpireTime(parseDateTime((String) requestBody.get("expireTime")));
        }

        @SuppressWarnings("unchecked")
        List<String> imageUrls = (List<String>) requestBody.get("imageUrls");

        itemService.updateItem(item, imageUrls, userId);
        return Result.success("修改成功");
    }

    /**
     * 下架物品
     */
    @PutMapping("/{id}/offline")
    public Result<String> offlineItem(@PathVariable Long id, @RequestBody Map<String, String> requestBody,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String roles = (String) request.getAttribute("roles");
        boolean isAdmin = roles != null && roles.contains("ADMIN");
        String reason = requestBody.get("reason");
        itemService.offlineItem(id, reason, userId, isAdmin);
        return Result.success("下架成功");
    }

    /**
     * 删除物品（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteItem(@PathVariable Long id, HttpServletRequest request) {
        String roles = (String) request.getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "没有权限访问");
        }
        itemService.deleteItem(id);
        return Result.success("删除成功");
    }

    /**
     * 兼容 "yyyy-MM-dd HH:mm:ss" 和 "yyyy-MM-dd" 两种日期格式
     */
    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
        }
    }
}
