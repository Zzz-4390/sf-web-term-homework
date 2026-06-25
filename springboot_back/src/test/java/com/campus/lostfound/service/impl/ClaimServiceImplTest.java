package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.ClaimApplication;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.mapper.ClaimMapper;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.StatusLogMapper;
import com.campus.lostfound.service.NoticeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClaimServiceImplTest {

    private ClaimMapper claimMapper;
    private ItemMapper itemMapper;
    private StatusLogMapper statusLogMapper;
    private ClaimServiceImpl claimService;

    @BeforeEach
    void setUp() {
        claimMapper = mock(ClaimMapper.class);
        itemMapper = mock(ItemMapper.class);
        statusLogMapper = mock(StatusLogMapper.class);
        NoticeService noticeService = mock(NoticeService.class);
        claimService = new ClaimServiceImpl(claimMapper, itemMapper, statusLogMapper, noticeService);
    }

    @Test
    void submitClaimGeneratesClaimNoBeforeInsert() {
        LostFoundItem item = new LostFoundItem();
        item.setId(10L);
        item.setOwnerId(1L);
        item.setStatus(1);
        when(itemMapper.selectItemDetail(10L)).thenReturn(item);
        when(claimMapper.selectPendingClaimByItemAndUser(any())).thenReturn(Collections.emptyList());

        claimService.submitClaim(10L, 2L, "The item has my initials on the back", null, null);

        ArgumentCaptor<ClaimApplication> claimCaptor = ArgumentCaptor.forClass(ClaimApplication.class);
        verify(claimMapper).insert(claimCaptor.capture());
        ClaimApplication inserted = claimCaptor.getValue();
        assertThat(inserted.getClaimNo()).startsWith("CL");
        assertThat(inserted.getClaimNo()).hasSizeGreaterThan(10);
        verify(itemMapper).updateStatus(any());
        verify(statusLogMapper).insert(any());
    }
}
