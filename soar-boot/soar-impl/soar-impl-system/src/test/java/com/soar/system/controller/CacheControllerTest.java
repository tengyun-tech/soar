package com.soar.system.controller;

import com.soar.cache.service.ICacheDataService;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CacheControllerTest {

    private final ICacheDataService cacheDataService = mock(ICacheDataService.class);
    private final CacheController controller = new CacheController(cacheDataService);

    @BeforeEach
    void setUpRequestContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("pageNum", "1");
        request.setParameter("pageSize", "10");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void listWrapsRowsAndTotalIntoTypedListData() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("key", "user:1");
        row.put("type", "1");

        when(cacheDataService.selectList(null, null, 1, 10)).thenReturn(Map.of(
                "rows", List.of(row),
                "total", 7L
        ));

        TypedResult<TypedListData<Map<String, Object>>> response = controller.list(null, null);

        assertThat(response.getCode()).isZero();
        assertThat(response.getData().getTotal()).isEqualTo(7L);
        assertThat(response.getData().getRows()).containsExactly(row);
    }

    @Test
    void removeAndRefreshUseTypedBooleanPayloads() throws Exception {
        when(cacheDataService.remove("cache:key")).thenReturn(true);
        when(cacheDataService.refresh("cache:key")).thenReturn(false);

        TypedResult<Boolean> remove = controller.remove("cache:key");
        TypedResult<Boolean> refresh = controller.refresh("cache:key");

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除成功");
        assertThat(remove.getData()).isTrue();

        assertThat(refresh.getCode()).isEqualTo(1);
        assertThat(refresh.getMsg()).isEqualTo("刷新失败");
        assertThat(refresh.getData()).isFalse();
    }

    @Test
    void removeReturnsTypedFailureWhenServiceThrows() throws Exception {
        when(cacheDataService.remove("boom")).thenThrow(new IllegalStateException("remove failed"));

        TypedResult<Boolean> response = controller.remove("boom");

        assertThat(response.getCode()).isEqualTo(1);
        assertThat(response.getMsg()).isEqualTo("remove failed");
        assertThat(response.getData()).isFalse();
    }
}
