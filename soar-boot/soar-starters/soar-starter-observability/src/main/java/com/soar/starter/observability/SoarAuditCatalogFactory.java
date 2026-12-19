package com.soar.starter.observability;

import com.soar.kernel.common.api.SoarPageResult;
import com.soar.kernel.common.audit.SoarAuditQuery;
import com.soar.kernel.common.audit.SoarAuditRecord;
import com.soar.kernel.common.audit.SoarAuditTrail;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SoarAuditCatalogFactory {

    private final SoarAuditTrail auditTrail;

    public SoarAuditCatalogFactory(SoarAuditTrail auditTrail) {
        this.auditTrail = auditTrail;
    }

    public SoarPageResult<SoarAuditRecord> page(SoarAuditQuery query) {
        List<SoarAuditRecord> items = auditTrail.snapshot();

        if (query.getMethod() != null && !query.getMethod().isBlank()) {
            String method = query.getMethod().toUpperCase(Locale.ROOT);
            items = items.stream()
                    .filter(item -> method.equalsIgnoreCase(item.method()))
                    .toList();
        }

        if (query.getStatus() != null) {
            items = items.stream()
                    .filter(item -> query.getStatus().intValue() == item.status())
                    .toList();
        }

        String keyword = query.getKeyword();
        if (keyword != null && !keyword.isBlank()) {
            String normalized = keyword.toLowerCase(Locale.ROOT);
            items = items.stream()
                    .filter(item -> contains(item.traceId(), normalized)
                            || contains(item.path(), normalized)
                            || contains(item.clientIp(), normalized))
                    .toList();
        }

        Comparator<SoarAuditRecord> comparator = switch (query.getSortBy()) {
            case "status" -> Comparator.comparingInt(SoarAuditRecord::status);
            case "durationMs" -> Comparator.comparingLong(SoarAuditRecord::durationMs);
            case "path" -> Comparator.comparing(SoarAuditRecord::path, Comparator.nullsLast(String::compareTo));
            case "method" -> Comparator.comparing(SoarAuditRecord::method, Comparator.nullsLast(String::compareTo));
            default -> Comparator.comparing(SoarAuditRecord::occurredAt, Comparator.nullsLast(String::compareTo));
        };
        if ("desc".equalsIgnoreCase(query.getSortOrder())) {
            comparator = comparator.reversed();
        }

        List<SoarAuditRecord> sortedItems = items.stream()
                .sorted(comparator)
                .toList();

        int fromIndex = Math.min((query.getPageNum() - 1) * query.getPageSize(), sortedItems.size());
        int toIndex = Math.min(fromIndex + query.getPageSize(), sortedItems.size());

        return new SoarPageResult<>(
                sortedItems.subList(fromIndex, toIndex),
                sortedItems.size(),
                query.getPageNum(),
                query.getPageSize()
        );
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }
}
