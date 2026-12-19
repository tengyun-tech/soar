package com.soar.starter.observability;

import com.soar.core.exception.ExceptionAdvice;
import com.soar.kernel.common.api.SoarApiException;
import com.soar.kernel.common.api.SoarErrorCode;
import com.soar.kernel.common.api.SoarFrameworkEndpoint;
import com.soar.kernel.common.audit.SoarAuditQuery;
import com.soar.kernel.common.audit.SoarAuditRecord;
import com.soar.kernel.common.audit.SoarAuditTrail;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SoarObservabilityAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarObservabilityAutoConfiguration.class))
            .withUserConfiguration(TestSupportConfiguration.class);

    @Test
    void registersObservabilitySupportBeansWithoutComponentScan() {
        contextRunner.run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(ExceptionAdvice.class);
            assertThat(context).hasSingleBean(SoarFrameworkExceptionAdvice.class);
            assertThat(context).hasSingleBean(SoarObservabilityProperties.class);
            assertThat(context).hasSingleBean(SoarHttpAuditRecorder.class);
            assertThat(context).hasSingleBean(SoarAuditCatalogFactory.class);
            assertThat(context).hasSingleBean(SoarFrontendTelemetryRecorder.class);
            assertThat(context).hasSingleBean(SoarFrontendTelemetryCatalogFactory.class);
            assertThat(context).hasSingleBean(SoarFrontendTelemetryController.class);
            assertThat(context).hasSingleBean(SimpleMeterRegistry.class);
            assertThat(context).hasBean("soarTraceIdFilterRegistrationBean");
        });
    }

    @Test
    void addsTraceIdHeaderRecordsAuditAndIncrementsMetrics() {
        contextRunner.run((context) -> {
            @SuppressWarnings("unchecked")
            FilterRegistrationBean<SoarTraceIdFilter> registrationBean =
                    (FilterRegistrationBean<SoarTraceIdFilter>) context.getBean("soarTraceIdFilterRegistrationBean");
            RecordingAuditRecorder recorder = (RecordingAuditRecorder) context.getBean(SoarHttpAuditRecorder.class);
            SimpleMeterRegistry meterRegistry = context.getBean(SimpleMeterRegistry.class);

            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/framework/health");
            request.addHeader("X-Forwarded-For", "10.0.0.8");
            request.addHeader("X-Trace-Id", "trace-from-client");
            MockHttpServletResponse response = new MockHttpServletResponse();

            registrationBean.getFilter().doFilter(request, response, new MockFilterChain());

            assertThat(response.getHeader("X-Trace-Id")).isEqualTo("trace-from-client");
            assertThat(recorder.events).hasSize(1);
            assertThat(recorder.events.get(0)).extracting(
                    SoarAuditRecord::traceId,
                    SoarAuditRecord::method,
                    SoarAuditRecord::path,
                    SoarAuditRecord::status,
                    SoarAuditRecord::clientIp
            ).containsExactly("trace-from-client", "GET", "/framework/health", 200, "10.0.0.8");
            assertThat(meterRegistry.get("soar.http.requests")
                    .tag("method", "GET")
                    .tag("status", "200")
                    .counter()
                    .count()).isEqualTo(1.0d);
        });
    }

    @Test
    void returnsTypedFrameworkErrorResponsesForAnnotatedControllers() throws Exception {
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new FrameworkTestController())
                .setControllerAdvice(new SoarFrameworkExceptionAdvice())
                .build();

        mockMvc.perform(get("/framework/test/illegal"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("bad_request"));

        mockMvc.perform(get("/framework/test/api"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.msg").value("forbidden"));

        mockMvc.perform(get("/framework/test/crash"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("internal_error"));
    }

    @Test
    void pagesAuditRecordsFromInMemoryTrail() {
        contextRunner.run((context) -> {
            SoarAuditCatalogFactory factory = context.getBean(SoarAuditCatalogFactory.class);
            RecordingAuditRecorder recorder = (RecordingAuditRecorder) context.getBean(SoarHttpAuditRecorder.class);
            recorder.record(new SoarAuditRecord("trace-1", "GET", "/framework/admin/health", 200, 3L, "127.0.0.1", "2026-07-01T00:00:00Z"));
            recorder.record(new SoarAuditRecord("trace-2", "POST", "/framework/admin/config", 201, 9L, "127.0.0.2", "2026-07-01T00:00:01Z"));
            recorder.record(new SoarAuditRecord("trace-3", "GET", "/framework/admin/audits", 200, 6L, "127.0.0.3", "2026-07-01T00:00:02Z"));

            SoarAuditQuery query = new SoarAuditQuery();
            query.setKeyword("admin");
            query.setMethod("GET");
            query.setSortBy("durationMs");
            query.setSortOrder("desc");

            assertThat(factory.page(query).getItems())
                    .extracting(SoarAuditRecord::traceId)
                    .containsExactly("trace-3", "trace-1");
        });
    }

    @Test
    void recordsFrontendTelemetryEventsAndIncrementsMetrics() {
        contextRunner.run((context) -> {
            SoarFrontendTelemetryController controller = context.getBean(SoarFrontendTelemetryController.class);
            SoarFrontendTelemetryCatalogFactory catalogFactory =
                    context.getBean(SoarFrontendTelemetryCatalogFactory.class);
            SimpleMeterRegistry meterRegistry = context.getBean(SimpleMeterRegistry.class);

            MockHttpServletRequest request = new MockHttpServletRequest("POST", "/telemetry/events");
            request.addHeader("X-Trace-Id", "telemetry-trace");
            controller.ingest(frontendTelemetryEvent(), request);

            assertThat(meterRegistry.get("soar.frontend.telemetry.events")
                    .tag("kind", "page_view")
                    .tag("appName", "Soar Example App")
                    .counter()
                    .count()).isEqualTo(1.0d);

            assertThat(catalogFactory.page(new com.soar.kernel.common.telemetry.SoarFrontendTelemetryQuery()).getItems())
                    .extracting(event -> event.getPage().getPath())
                    .containsExactly("/framework/example/health");
        });
    }

    @Test
    void inMemoryHttpAuditRecorderKeepsNewestRecordsWithinCapacity() {
        InMemorySoarHttpAuditRecorder recorder = new InMemorySoarHttpAuditRecorder(2);

        recorder.record(new SoarAuditRecord("trace-1", "GET", "/one", 200, 1L, "127.0.0.1", "2026-07-01T00:00:00Z"));
        recorder.record(new SoarAuditRecord("trace-2", "POST", "/two", 201, 2L, "127.0.0.2", "2026-07-01T00:00:01Z"));
        recorder.record(new SoarAuditRecord("trace-3", "DELETE", "/three", 204, 3L, "127.0.0.3", "2026-07-01T00:00:02Z"));

        assertThat(recorder.snapshot())
                .extracting(SoarAuditRecord::traceId)
                .containsExactly("trace-2", "trace-3");
    }

    @Test
    void convertsDeprecatedHttpAuditEventToAuditRecord() {
        SoarHttpAuditEvent event = new SoarHttpAuditEvent(
                "trace-legacy",
                "PUT",
                "/legacy",
                202,
                12L,
                "10.0.0.9"
        );

        SoarAuditRecord record = event.toAuditRecord("2026-07-03T10:00:00Z");

        assertThat(record).extracting(
                SoarAuditRecord::traceId,
                SoarAuditRecord::method,
                SoarAuditRecord::path,
                SoarAuditRecord::status,
                SoarAuditRecord::durationMs,
                SoarAuditRecord::clientIp,
                SoarAuditRecord::occurredAt
        ).containsExactly(
                "trace-legacy",
                "PUT",
                "/legacy",
                202,
                12L,
                "10.0.0.9",
                "2026-07-03T10:00:00Z"
        );
    }

    @Configuration(proxyBeanMethods = false)
    static class TestSupportConfiguration {

        @Bean
        SimpleMeterRegistry meterRegistry() {
            return new SimpleMeterRegistry();
        }

        @Bean
        SoarHttpAuditRecorder soarHttpAuditRecorder() {
            return new RecordingAuditRecorder();
        }
    }

    static class RecordingAuditRecorder implements SoarHttpAuditRecorder, SoarAuditTrail {

        private final List<SoarAuditRecord> events = new ArrayList<>();

        @Override
        public void record(SoarAuditRecord event) {
            events.add(event);
        }

        @Override
        public List<SoarAuditRecord> snapshot() {
            return List.copyOf(events);
        }
    }

    private static com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent frontendTelemetryEvent() {
        com.soar.kernel.common.telemetry.SoarFrontendTelemetryPageContext page =
                new com.soar.kernel.common.telemetry.SoarFrontendTelemetryPageContext();
        page.setPath("/framework/example/health");
        page.setHref("http://localhost/framework/example/health");
        page.setTitle("Health");
        page.setRouteName("health");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("source", "navigation");
        payload.put("referrer", "http://localhost/");

        com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent event =
                new com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent();
        event.setKind("page_view");
        event.setAppName("Soar Example App");
        event.setTimestamp("2026-07-02T12:00:00Z");
        event.setPage(page);
        event.setPayload(payload);
        return event;
    }

    @SoarFrameworkEndpoint
    @RestController
    static class FrameworkTestController {

        @GetMapping("/framework/test/illegal")
        String illegal() {
            throw new IllegalArgumentException("bad_request");
        }

        @GetMapping("/framework/test/api")
        String api() {
            throw new SoarApiException(SoarErrorCode.FORBIDDEN, "forbidden");
        }

        @GetMapping("/framework/test/crash")
        String crash() {
            throw new IllegalStateException("boom");
        }
    }
}
