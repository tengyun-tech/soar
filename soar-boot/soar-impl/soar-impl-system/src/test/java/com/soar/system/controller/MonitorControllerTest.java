package com.soar.system.controller;

import com.soar.cache.model.CacheInfo;
import com.soar.cache.redis.ICacheService;
import com.soar.common.model.TypedResult;
import com.soar.web.domain.Server;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MonitorControllerTest {

    private final ICacheService cacheService = mock(ICacheService.class);

    @Test
    void serverUsesTypedResponseAndInjectsCacheSnapshot() {
        CacheInfo cacheInfo = new CacheInfo();
        cacheInfo.setVersion("7.0");
        when(cacheService.getCacheInfo()).thenReturn(cacheInfo);

        TestableMonitorController controller = new TestableMonitorController(cacheService);

        TypedResult<Server> response = controller.server();

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData()).isSameAs(controller.server);
        assertThat(response.getData().getCache()).isSameAs(cacheInfo);
    }

    static class TestableMonitorController extends MonitorController {
        private final Server server = new NoopServer();

        TestableMonitorController(ICacheService cacheService) {
            super(cacheService);
        }

        @Override
        protected Server createServer() {
            return server;
        }
    }

    static class NoopServer extends Server {
        @Override
        public void copyTo() {
        }
    }
}
