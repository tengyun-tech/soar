package com.soar.starter.observability;

import com.soar.kernel.common.api.SoarPageResult;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryQuery;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryTrail;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SoarFrontendTelemetryCatalogFactory {

    private final SoarFrontendTelemetryTrail trail;

    public SoarFrontendTelemetryCatalogFactory(SoarFrontendTelemetryTrail trail) {
        this.trail = trail;
    }

    public SoarPageResult<SoarFrontendTelemetryEvent> page(SoarFrontendTelemetryQuery query) {
        List<SoarFrontendTelemetryEvent> snapshot = trail.snapshot();
        Stream<SoarFrontendTelemetryEvent> stream = snapshot.stream()
                .filter(event -> matchesKeyword(event, query.getKeyword()))
                .filter(event -> matchesExact(event.getKind(), query.getKind()))
                .filter(event -> matchesExact(event.getAppName(), query.getAppName()));

        Comparator<SoarFrontendTelemetryEvent> comparator = comparatorFor(query.getSortBy());
        if ("desc".equalsIgnoreCase(query.getSortOrder())) {
            comparator = comparator.reversed();
        }

        List<SoarFrontendTelemetryEvent> filtered = stream
                .sorted(comparator)
                .collect(Collectors.toList());

        int pageNum = query.getPageNum();
        int pageSize = query.getPageSize();
        int start = Math.max(0, (pageNum - 1) * pageSize);
        int end = Math.min(filtered.size(), start + pageSize);
        List<SoarFrontendTelemetryEvent> pageItems = start >= filtered.size()
                ? List.of()
                : filtered.subList(start, end);

        return new SoarPageResult<>(pageItems, filtered.size(), pageNum, pageSize);
    }

    private boolean matchesKeyword(SoarFrontendTelemetryEvent event, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        String normalizedKeyword = keyword.toLowerCase(Locale.ROOT);
        return Stream.of(
                        event.getKind(),
                        event.getAppName(),
                        event.getTimestamp(),
                        event.getPage() == null ? null : event.getPage().getPath(),
                        event.getPage() == null ? null : event.getPage().getHref(),
                        event.getPage() == null ? null : event.getPage().getTitle(),
                        event.getPage() == null ? null : event.getPage().getRouteName(),
                        event.getPayload() == null ? null : flattenPayload(event.getPayload())
                )
                .filter(StringUtils::hasText)
                .map(value -> value.toLowerCase(Locale.ROOT))
                .anyMatch(value -> value.contains(normalizedKeyword));
    }

    private String flattenPayload(Map<String, Object> payload) {
        return payload.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + "=" + Objects.toString(entry.getValue(), ""))
                .collect(Collectors.joining(","));
    }

    private boolean matchesExact(String actual, String expected) {
        return !StringUtils.hasText(expected) || expected.equals(actual);
    }

    private Comparator<SoarFrontendTelemetryEvent> comparatorFor(String sortBy) {
        if ("kind".equals(sortBy)) {
            return Comparator.comparing(
                    SoarFrontendTelemetryEvent::getKind,
                    Comparator.nullsLast(String::compareToIgnoreCase)
            );
        }
        if ("appName".equals(sortBy)) {
            return Comparator.comparing(
                    SoarFrontendTelemetryEvent::getAppName,
                    Comparator.nullsLast(String::compareToIgnoreCase)
            );
        }
        if ("path".equals(sortBy)) {
            return Comparator.comparing(
                    event -> event.getPage() == null ? null : event.getPage().getPath(),
                    Comparator.nullsLast(String::compareToIgnoreCase)
            );
        }
        return Comparator.comparing(
                SoarFrontendTelemetryEvent::getTimestamp,
                Comparator.nullsLast(String::compareToIgnoreCase)
        );
    }
}
