package com.soar.kernel.core.app;

import com.soar.kernel.common.api.SoarPageQuery;
import com.soar.kernel.common.api.SoarPageResult;
import com.soar.kernel.common.app.SoarCapabilityDescriptor;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.kernel.common.app.SoarStarterDescriptor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SoarCapabilityCatalogFactory {
    private final List<SoarStarterDescriptor> starterDescriptors;
    private final List<SoarModuleDescriptor> moduleDescriptors;

    public SoarCapabilityCatalogFactory(
            List<SoarStarterDescriptor> starterDescriptors,
            List<SoarModuleDescriptor> moduleDescriptors
    ) {
        this.starterDescriptors = starterDescriptors == null ? List.of() : List.copyOf(starterDescriptors);
        this.moduleDescriptors = moduleDescriptors == null ? List.of() : List.copyOf(moduleDescriptors);
    }

    public SoarPageResult<SoarCapabilityDescriptor> page(SoarPageQuery query, String type) {
        List<SoarCapabilityDescriptor> items = new ArrayList<>();
        if (!"module".equalsIgnoreCase(type)) {
            for (SoarStarterDescriptor item : starterDescriptors) {
                items.add(new SoarCapabilityDescriptor(
                        "starter",
                        item.getId(),
                        item.getName(),
                        item.getDescription(),
                        null
                ));
            }
        }
        if (!"starter".equalsIgnoreCase(type)) {
            for (SoarModuleDescriptor item : moduleDescriptors) {
                items.add(new SoarCapabilityDescriptor(
                        "module",
                        item.getId(),
                        item.getName(),
                        item.getDescription(),
                        item.getLegacyModule()
                ));
            }
        }

        String keyword = query.getKeyword();
        if (keyword != null && !keyword.isBlank()) {
            String normalized = keyword.toLowerCase(Locale.ROOT);
            items = items.stream()
                    .filter(item -> contains(item.getId(), normalized)
                            || contains(item.getName(), normalized)
                            || contains(item.getDescription(), normalized)
                            || contains(item.getLegacyModule(), normalized))
                    .toList();
        }

        Comparator<SoarCapabilityDescriptor> comparator = switch (query.getSortBy()) {
            case "name" -> Comparator.comparing(SoarCapabilityDescriptor::getName);
            case "kind" -> Comparator.comparing(SoarCapabilityDescriptor::getKind);
            default -> Comparator.comparing(SoarCapabilityDescriptor::getId);
        };
        if ("desc".equalsIgnoreCase(query.getSortOrder())) {
            comparator = comparator.reversed();
        }

        List<SoarCapabilityDescriptor> sortedItems = items.stream()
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
