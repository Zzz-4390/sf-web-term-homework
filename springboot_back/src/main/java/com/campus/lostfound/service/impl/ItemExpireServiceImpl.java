package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.ItemStatusLog;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.StatusLogMapper;
import com.campus.lostfound.service.ItemExpireService;
import com.campus.lostfound.service.NoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品过期自动下架服务实现类
 */
@Service
public class ItemExpireServiceImpl implements ItemExpireService {

    private static final Logger log = LoggerFactory.getLogger(ItemExpireServiceImpl.class);

    private final ItemMapper itemMapper;
    private final StatusLogMapper statusLogMapper;
    private final NoticeService noticeService;

    @Autowired
    public ItemExpireServiceImpl(ItemMapper itemMapper,
                                 StatusLogMapper statusLogMapper,
                                 NoticeService noticeService) {
        this.itemMapper = itemMapper;
        this.statusLogMapper = statusLogMapper;
        this.noticeService = noticeService;
    }

    @Override
    @Scheduled(cron = "0/10 * * * * ?") // 每10秒执行一次
    @Transactional(rollbackFor = Exception.class)
    public void processExpiredItems() {
        // 查询已过期待下架物品（status in (1,2) 且 expire_time < now()）
        List<LostFoundItem> expiredItems = itemMapper.selectExpiredItems();

        if (expiredItems.isEmpty()) {
            log.info("没有需要过期下架的物品");
            return;
        }

        log.info("发现 {} 个过期物品，开始处理", expiredItems.size());

        for (LostFoundItem item : expiredItems) {
            // 记录原状态
            Integer fromStatus = item.getStatus();

            // 更新状态为已过期
            item.setStatus(4);
            item.setUpdateTime(LocalDateTime.now());
            itemMapper.updateById(item);

            // 写入状态日志
            ItemStatusLog statusLog = new ItemStatusLog();
            statusLog.setItemId(item.getId());
            statusLog.setFromStatus(fromStatus);
            statusLog.setToStatus(4);
            statusLog.setOperatorId(8L); // 系统操作（系统用户ID）
            statusLog.setReason("物品已过期，自动下架");
            statusLog.setCreateTime(LocalDateTime.now());
            statusLogMapper.insert(statusLog);

            // 发送通知给发布人
            noticeService.sendNotice(
                    item.getOwnerId(),
                    "物品已过期下架",
                    "您的物品（" + (item.getTitle() != null ? item.getTitle() : "ID: " + item.getId()) + "）已超过有效期，系统已自动下架。",
                    2, // 过期通知
                    item.getId()
            );
        }

        log.info("成功处理 {} 个过期物品", expiredItems.size());
    }
}
