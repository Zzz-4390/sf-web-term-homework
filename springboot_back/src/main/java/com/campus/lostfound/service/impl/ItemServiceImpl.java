package com.campus.lostfound.service.impl;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.entity.ItemImage;
import com.campus.lostfound.entity.ItemStatusLog;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.StatusLogMapper;
import com.campus.lostfound.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 失物招领物品服务实现类
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;
    private final StatusLogMapper statusLogMapper;

    @Autowired
    public ItemServiceImpl(ItemMapper itemMapper,
                           StatusLogMapper statusLogMapper) {
        this.itemMapper = itemMapper;
        this.statusLogMapper = statusLogMapper;
    }

    @Override
    public PageResult<Map<String, Object>> selectItemPage(int pageNum, int pageSize, Map<String, Object> params) {
        int offset = (pageNum - 1) * pageSize;
        params.put("offset", offset);
        params.put("pageSize", pageSize);

        long total = itemMapper.countItemPage(params);
        List<LostFoundItem> itemList = itemMapper.selectItemPage(params);

        // 批量查询图片
        List<Long> itemIds = itemList.stream().map(LostFoundItem::getId).collect(java.util.stream.Collectors.toList());
        List<ItemImage> allImages = new java.util.ArrayList<>();
        if (!itemIds.isEmpty()) {
            allImages = itemMapper.selectImagesByItemIds(itemIds);
        }

        // 按 itemId 分组
        java.util.Map<Long, List<String>> imageMap = new java.util.HashMap<>();
        for (ItemImage img : allImages) {
            imageMap.computeIfAbsent(img.getItemId(), k -> new java.util.ArrayList<>()).add(img.getImageUrl());
        }

        // 将entity转为Map
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (LostFoundItem item : itemList) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", item.getId());
            map.put("itemNo", item.getItemNo());
            map.put("title", item.getTitle());
            map.put("itemType", item.getItemType());
            map.put("categoryId", item.getCategoryId());
            map.put("locationId", item.getLocationId());
            map.put("ownerId", item.getOwnerId());
            map.put("itemName", item.getItemName());
            map.put("color", item.getColor());
            map.put("brand", item.getBrand());
            map.put("featureDesc", item.getFeatureDesc());
            map.put("occurTime", item.getOccurTime());
            map.put("contactName", item.getContactName());
            map.put("contactPhone", item.getContactPhone());
            map.put("imageUrl", item.getImageUrl());
            map.put("images", imageMap.getOrDefault(item.getId(), new java.util.ArrayList<>()));
            map.put("status", item.getStatus());
            map.put("expireTime", item.getExpireTime());
            map.put("viewCount", item.getViewCount());
            map.put("publishTime", item.getPublishTime());
            // 联表查询字段
            map.put("categoryName", item.getCategoryName());
            map.put("locationName", item.getLocationName());
            map.put("ownerRealName", item.getOwnerRealName());
            map.put("ownerAvatarUrl", item.getOwnerAvatarUrl());
            list.add(map);
        }

        return new PageResult<>(total, pageNum, pageSize, list);
    }

    @Override
    public Map<String, Object> selectItemDetail(Long id, Long userId) {
        LostFoundItem item = itemMapper.selectItemDetail(id);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }

        Map<String, Object> detail = new java.util.HashMap<>();
        detail.put("id", item.getId());
        detail.put("itemNo", item.getItemNo());
        detail.put("title", item.getTitle());
        detail.put("itemType", item.getItemType());
        detail.put("categoryId", item.getCategoryId());
        detail.put("locationId", item.getLocationId());
        detail.put("ownerId", item.getOwnerId());
        detail.put("itemName", item.getItemName());
        detail.put("color", item.getColor());
        detail.put("brand", item.getBrand());
        detail.put("featureDesc", item.getFeatureDesc());
        detail.put("occurTime", item.getOccurTime());
        detail.put("contactName", item.getContactName());
        detail.put("contactPhone", item.getContactPhone());
        detail.put("imageUrl", item.getImageUrl());
        detail.put("status", item.getStatus());
        detail.put("expireTime", item.getExpireTime());
        detail.put("viewCount", item.getViewCount());
        detail.put("publishTime", item.getPublishTime());
        detail.put("createTime", item.getCreateTime());
        detail.put("updateTime", item.getUpdateTime());
        // 联表查询字段
        detail.put("categoryName", item.getCategoryName());
        detail.put("locationName", item.getLocationName());
        detail.put("ownerRealName", item.getOwnerRealName());
        detail.put("ownerAvatarUrl", item.getOwnerAvatarUrl());

        // 查询图片列表
        List<ItemImage> images = itemMapper.selectImagesByItemId(id);
        detail.put("images", images);

        // 是否可认领
        Integer status = item.getStatus();
        detail.put("canClaim", status != null && status == 1);

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishItem(LostFoundItem item, List<String> imageUrls, Long userId) {
        // 参数校验
        if (item.getTitle() == null || item.getTitle().length() < 2 || item.getTitle().length() > 100) {
            throw new BusinessException("标题长度需在2-100字之间");
        }
        if (item.getItemName() == null || item.getItemName().length() < 2 || item.getItemName().length() > 80) {
            throw new BusinessException("物品名称长度需在2-80字之间");
        }
        if (item.getItemType() == null || (item.getItemType() != 1 && item.getItemType() != 2)) {
            throw new BusinessException("请选择正确的信息类型");
        }
        if (item.getCategoryId() == null || item.getCategoryId().trim().isEmpty()) {
            throw new BusinessException("请输入物品分类");
        }
        if (item.getLocationId() == null || item.getLocationId().trim().isEmpty()) {
            throw new BusinessException("请输入发生地点");
        }
        if (item.getOccurTime() == null) {
            throw new BusinessException("请选择遗失/拾取时间");
        }
        if (item.getContactName() == null || item.getContactName().trim().isEmpty()) {
            throw new BusinessException("联系人不能为空");
        }
        if (item.getContactPhone() == null || item.getContactPhone().trim().isEmpty()) {
            throw new BusinessException("联系电话不能为空");
        }
        if (item.getExpireTime() == null) {
            throw new BusinessException("请选择过期时间");
        }
        if (item.getFeatureDesc() == null || item.getFeatureDesc().length() < 10 || item.getFeatureDesc().length() > 500) {
            throw new BusinessException("特征描述长度需在10-500字之间");
        }
        if (item.getContactPhone() != null && !item.getContactPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        if (item.getOccurTime() != null && item.getOccurTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("遗失/拾取时间不能晚于当前时间");
        }
        if (item.getExpireTime() != null && item.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("过期时间必须晚于当前时间");
        }

        // 功能一：关键信息重复校验（优先级高）— 同一用户 itemName + title 完全一致则禁止发布
        Map<String, Object> dupParams = new HashMap<>();
        dupParams.put("ownerId", userId);
        dupParams.put("itemName", item.getItemName());
        dupParams.put("title", item.getTitle());
        List<LostFoundItem> duplicates = itemMapper.selectDuplicateItem(dupParams);
        if (duplicates != null && !duplicates.isEmpty()) {
            throw new BusinessException("你近期已发布过相似的招领 / 寻物信息，请勿重复提交");
        }

        // 功能二：发布频率限流 — 10分钟内同一用户最多发布1条（失物+拾物合计）
        int recentCount = itemMapper.countRecentItems(userId);
        if (recentCount >= 1) {
            throw new BusinessException("发布过于频繁，请稍后再试");
        }

        item.setItemNo(generateBusinessNo("IT"));

        // 设置发布信息
        item.setOwnerId(userId);
        item.setStatus(1); // 待认领
        item.setViewCount(0);
        item.setPublishTime(LocalDateTime.now());
        item.setCreateTime(LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());

        // 设置封面图为第一张
        if (imageUrls != null && !imageUrls.isEmpty()) {
            item.setImageUrl(imageUrls.get(0));
        }

        itemMapper.insert(item);

        if (imageUrls != null && !imageUrls.isEmpty()) {
            for (int i = 0; i < imageUrls.size(); i++) {
                ItemImage image = new ItemImage();
                image.setItemId(item.getId());
                image.setImageUrl(imageUrls.get(i));
                image.setSortNo(i);
                image.setCreateTime(LocalDateTime.now());
                itemMapper.insertImage(image);
            }
        }

        // 写入状态日志
        ItemStatusLog statusLog = new ItemStatusLog();
        statusLog.setItemId(item.getId());
        statusLog.setFromStatus(null);
        statusLog.setToStatus(1);
        statusLog.setOperatorId(userId);
        statusLog.setReason("发布物品");
        statusLog.setCreateTime(LocalDateTime.now());
        statusLogMapper.insert(statusLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateItem(LostFoundItem item, List<String> imageUrls, Long userId) {
        LostFoundItem existing = itemMapper.selectItemDetail(item.getId());
        if (existing == null) {
            throw new BusinessException("物品不存在");
        }

        // 仅待认领状态可修改（普通用户）
        if (existing.getStatus() != 1) {
            throw new BusinessException("当前状态不允许修改");
        }

        // 权限校验：发布人或管理员
        if (!existing.getOwnerId().equals(userId)) {
            throw new BusinessException("只有发布人或管理员才能修改");
        }

        // expireTime 校验
        if (item.getExpireTime() != null && item.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("过期时间必须晚于当前时间");
        }

        // occurTime 校验
        if (item.getOccurTime() != null && item.getOccurTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("遗失/拾取时间不能晚于当前时间");
        }

        item.setUpdateTime(LocalDateTime.now());
        itemMapper.updateById(item);

        // 替换图片：如果传入了新的图片列表，先删除旧图片再插入新图片
        if (imageUrls != null) {
            itemMapper.deleteImagesByItemId(item.getId());
            if (!imageUrls.isEmpty()) {
                item.setImageUrl(imageUrls.get(0));
                itemMapper.updateById(item);
                for (int i = 0; i < imageUrls.size(); i++) {
                    ItemImage image = new ItemImage();
                    image.setItemId(item.getId());
                    image.setImageUrl(imageUrls.get(i));
                    image.setSortNo(i);
                    image.setCreateTime(LocalDateTime.now());
                    itemMapper.insertImage(image);
                }
            } else {
                item.setImageUrl(null);
                itemMapper.updateById(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlineItem(Long id, String reason, Long userId, boolean isAdmin) {
        LostFoundItem item = itemMapper.selectItemDetail(id);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }

        if (item.getStatus() != 1 && item.getStatus() != 2) {
            throw new BusinessException("当前状态不允许下架");
        }

        // 权限校验：只有发布人自己或管理员可以下架
        if (!item.getOwnerId().equals(userId) && !isAdmin) {
            throw new BusinessException("只有发布人或管理员才能下架物品");
        }

        Integer fromStatus = item.getStatus();

        // 更新状态为已下架
        Map<String, Object> statusParams = new HashMap<>();
        statusParams.put("id", id);
        statusParams.put("status", 5);
        itemMapper.updateStatus(statusParams);

        // 写入状态日志
        ItemStatusLog statusLog = new ItemStatusLog();
        statusLog.setItemId(id);
        statusLog.setFromStatus(fromStatus);
        statusLog.setToStatus(5);
        statusLog.setOperatorId(userId);
        statusLog.setReason(reason != null ? reason : "手动下架");
        statusLog.setCreateTime(LocalDateTime.now());
        statusLogMapper.insert(statusLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long id) {
        LostFoundItem item = itemMapper.selectItemDetail(id);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }
        Map<String, Object> statusParams = new HashMap<>();
        statusParams.put("id", id);
        statusParams.put("status", 5);
        itemMapper.updateStatus(statusParams);
    }

    @Override
    public void incrementViewCount(Long id) {
        LostFoundItem item = itemMapper.selectItemDetail(id);
        if (item != null) {
            item.setViewCount(item.getViewCount() == null ? 1 : item.getViewCount() + 1);
            itemMapper.updateById(item);
        }
    }

    private String generateBusinessNo(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return prefix + timestamp + random;
    }
}
