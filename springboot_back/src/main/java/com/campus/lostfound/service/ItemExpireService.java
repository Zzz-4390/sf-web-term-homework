package com.campus.lostfound.service;

/**
 * 物品过期自动下架服务接口
 */
public interface ItemExpireService {

    /**
     * 自动过期下架处理
     * 查询已过期待下架物品，批量更新status=4，写入状态日志和通知
     */
    void processExpiredItems();
}
