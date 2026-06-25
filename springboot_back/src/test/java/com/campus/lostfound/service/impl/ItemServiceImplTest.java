package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.ItemImage;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.StatusLogMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ItemServiceImplTest {

    private ItemMapper itemMapper;
    private StatusLogMapper statusLogMapper;
    private ItemServiceImpl itemService;

    @BeforeEach
    void setUp() {
        itemMapper = mock(ItemMapper.class);
        statusLogMapper = mock(StatusLogMapper.class);
        itemService = new ItemServiceImpl(itemMapper, statusLogMapper);
        when(itemMapper.selectDuplicateItem(any())).thenReturn(Collections.emptyList());
    }

    @Test
    void publishItemGeneratesNonFixedItemNoAndPersistsUploadedImages() {
        LostFoundItem item = validItem();
        when(itemMapper.insert(any())).thenAnswer(invocation -> {
            LostFoundItem inserted = invocation.getArgument(0);
            inserted.setId(88L);
            return 1;
        });

        itemService.publishItem(item, Arrays.asList("/uploads/a.jpg", "/uploads/b.jpg"), 7L);

        assertThat(item.getItemNo()).startsWith("IT");
        assertThat(item.getItemNo()).doesNotEndWith("0001");
        assertThat(item.getImageUrl()).isEqualTo("/uploads/a.jpg");

        ArgumentCaptor<ItemImage> imageCaptor = ArgumentCaptor.forClass(ItemImage.class);
        verify(itemMapper, times(2)).insertImage(imageCaptor.capture());
        assertThat(imageCaptor.getAllValues())
                .extracting(ItemImage::getItemId, ItemImage::getImageUrl, ItemImage::getSortNo)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(88L, "/uploads/a.jpg", 0),
                        org.assertj.core.groups.Tuple.tuple(88L, "/uploads/b.jpg", 1)
                );
        verify(statusLogMapper).insert(any());
    }

    @Test
    void publishItemRejectsMissingOccurTimeBeforeDatabaseInsert() {
        LostFoundItem item = validItem();
        item.setOccurTime(null);

        assertThatThrownBy(() -> itemService.publishItem(item, Collections.emptyList(), 7L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("时间");
    }

    private LostFoundItem validItem() {
        LostFoundItem item = new LostFoundItem();
        item.setTitle("Lost phone");
        item.setItemName("Phone");
        item.setItemType(1);
        item.setCategoryId("证件卡片");
        item.setLocationId("图书馆");
        item.setColor("Black");
        item.setFeatureDesc("Black phone with a clear case");
        item.setOccurTime(LocalDateTime.now().minusHours(1));
        item.setExpireTime(LocalDateTime.now().plusDays(7));
        item.setContactName("Alice");
        item.setContactPhone("13800000000");
        return item;
    }
}
