package com.campus.lostfound.mapper;

import com.campus.lostfound.entity.ItemImage;
import com.campus.lostfound.entity.LostFoundItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 物品Mapper接口 - 核心多表联查
 */
@Mapper
public interface ItemMapper {

    /**
     * 物品分页查询，联查分类、地点、发布人
     */
    List<LostFoundItem> selectItemPage(Map<String, Object> params);

    /**
     * 统计物品总数
     */
    Long countItemPage(Map<String, Object> params);

    /**
     * 物品详情，联查分类名称、地点名称、发布人真实姓名、头像
     */
    LostFoundItem selectItemDetail(@Param("id") Long id);

    /**
     * 查询物品图片列表
     */
    List<ItemImage> selectImagesByItemId(@Param("itemId") Long itemId);

    /**
     * 批量查询物品图片列表
     */
    List<ItemImage> selectImagesByItemIds(@Param("itemIds") List<Long> itemIds);

    /**
     * 发布物品
     */
    int insert(LostFoundItem item);

    int insertImage(ItemImage image);

    /**
     * 修改物品
     */
    int updateById(LostFoundItem item);

    /**
     * 更新物品状态
     */
    int updateStatus(Map<String, Object> params);

    /**
     * 关键信息重复校验：同一用户 itemName + title 完全一致则禁止发布
     */
    List<LostFoundItem> selectDuplicateItem(Map<String, Object> params);

    /**
     * 发布频率校验：统计该用户最近10分钟内发布的物品总数（失物+拾物）
     */
    int countRecentItems(@Param("ownerId") Long ownerId);

    /**
     * 查询已过期待下架物品(status IN (1,2) AND expireTime < NOW())
     */
    List<LostFoundItem> selectExpiredItems();

    /**
     * 删除物品的所有图片
     */
    int deleteImagesByItemId(@Param("itemId") Long itemId);
}
