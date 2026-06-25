package com.campus.lostfound.service;

import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.entity.LostFoundItem;

import java.util.List;
import java.util.Map;

/**
 * 失物招领物品服务接口
 */
public interface ItemService {

    /**
     * 分页查询物品
     *
     * @param pageNum  当前页
     * @param pageSize 每页条数
     * @param params   查询参数
     * @return 分页结果
     */
    PageResult<Map<String, Object>> selectItemPage(int pageNum, int pageSize, Map<String, Object> params);

    /**
     * 物品详情带收藏状态
     *
     * @param id     物品ID
     * @param userId 当前用户ID
     * @return 物品详情Map
     */
    Map<String, Object> selectItemDetail(Long id, Long userId);

    /**
     * 发布物品
     *
     * @param item      物品信息
     * @param imageUrls 图片URL列表
     * @param userId    发布人ID
     */
    void publishItem(LostFoundItem item, List<String> imageUrls, Long userId);

    /**
     * 修改物品
     *
     * @param item      物品信息
     * @param imageUrls 图片URL列表（null表示不修改图片）
     * @param userId    当前用户ID
     */
    void updateItem(LostFoundItem item, List<String> imageUrls, Long userId);

    /**
     * 下架物品
     *
     * @param id      物品ID
     * @param reason  下架原因
     * @param userId  当前用户ID
     * @param isAdmin 是否为管理员
     */
    void offlineItem(Long id, String reason, Long userId, boolean isAdmin);

    /**
     * 删除物品（管理员）
     *
     * @param id 物品ID
     */
    void deleteItem(Long id);

    /**
     * 增加浏览次数
     *
     * @param id 物品ID
     */
    void incrementViewCount(Long id);
}
