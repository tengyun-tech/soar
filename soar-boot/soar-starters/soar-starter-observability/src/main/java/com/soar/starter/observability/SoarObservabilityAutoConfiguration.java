package com.soar.starter.observability;

import com.soar.core.exception.ExceptionAdvice;
import com.soar.kernel.common.audit.SoarAuditTrail;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryTrail;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.filter.OncePerRequestFilter;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass({Filter.class, OncePerRequestFilter.class})
@EnableConfigurationProperties(SoarObservabilityProperties.class)
@Import(ExceptionAdvice.class)
public class SoarObservabilityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SoarFrameworkExceptionAdvice soarFrameworkExceptionAdvice() {
        return new SoarFrameworkExceptionAdvice();
    }

    @Bean
    @ConditionalOnMissingBean(name = "soarObservabilityStarterDescriptor")
    public SoarStarterDescriptor soarObservabilityStarterDescriptor() {
        return new SoarStarterDescriptor(
                "soar-starter-observability",
                "Observability Starter",
                "Exception, traceId, HTTP audit and request metrics support"
        );
    }

    @Bean
    @ConditionalOnMissingBean(SoarHttpAuditRecorder.class)
    public InMemorySoarHttpAuditRecorder soarHttpAuditRecorder(SoarObservabilityProperties properties) {
        return new InMemorySoarHttpAuditRecorder(properties.getAuditBufferSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public SoarAuditCatalogFactory soarAuditCatalogFactory(SoarHttpAuditRecorder recorder) {
        if (!(recorder instanceof SoarAuditTrail auditTrail)) {
            throw new IllegalStateException("SoarHttpAuditRecorder must also implement SoarAuditTrail");
        }
        return new SoarAuditCatalogFactory(auditTrail);
    }

    @Bean
    @ConditionalOnMissingBean(SoarFrontendTelemetryRecorder.class)
    public InMemorySoarFrontendTelemetryRecorder soarFrontendTelemetryRecorder(
            SoarObservabilityProperties properties
    ) {
        return new InMemorySoarFrontendTelemetryRecorder(properties.getFrontendTelemetryBufferSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public SoarFrontendTelemetryCatalogFactory soarFrontendTelemetryCatalogFactory(
            SoarFrontendTelemetryRecorder recorder
    ) {
        if (!(recorder instanceof SoarFrontendTelemetryTrail telemetryTrail)) {
            throw new IllegalStateException(
                    "SoarFrontendTelemetryRecorder must also implement SoarFrontendTelemetryTrail"
            );
        }
        return new SoarFrontendTelemetryCatalogFactory(telemetryTrail);
    }

    @Bean
    @ConditionalOnMissingBean
    public SoarFrontendTelemetryController soarFrontendTelemetryController(
            SoarFrontendTelemetryRecorder recorder,
            SoarObservabilityProperties properties,
            ObjectProvider<MeterRegistry> meterRegistryProvider
    ) {
        return new SoarFrontendTelemetryController(recorder, properties, meterRegistryProvider);
    }

    @Bean
    @ConditionalOnMissingBean(name = "soarTraceIdFilterRegistrationBean")
    public FilterRegistrationBean<SoarTraceIdFilter> soarTraceIdFilterRegistrationBean(
            SoarObservabilityProperties properties,
            SoarHttpAuditRecorder auditRecorder,
            ObjectProvider<MeterRegistry> meterRegistryProvider
    ) {
        FilterRegistrationBean<SoarTraceIdFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new SoarTraceIdFilter(properties, auditRecorder, meterRegistryProvider));
        registrationBean.setName("soarTraceIdFilter");
        registrationBean.setOrder(properties.getFilterOrder());
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }
}
