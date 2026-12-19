package com.soar.kernel.core.app;

import com.soar.kernel.common.api.SoarPageQuery;
import com.soar.kernel.common.api.SoarPageResult;
import com.soar.kernel.common.app.SoarCapabilityDescriptor;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoarCapabilityCatalogFactoryTest {

    @Test
    void filtersSortsAndPagesCapabilities() {
        SoarCapabilityCatalogFactory factory = new SoarCapabilityCatalogFactory(
                List.of(
                        new SoarStarterDescriptor("soar-starter-web", "Web Starter", "Web support"),
                        new SoarStarterDescriptor("soar-starter-auth", "Auth Starter", "Auth support")
                ),
                List.of(
                        new SoarModuleDescriptor("soar-module-system", "System Module", "System support", "soar-impl-system")
                )
        );

        SoarPageQuery query = new SoarPageQuery();
        query.setKeyword("support");
        query.setSortBy("name");
        query.setSortOrder("desc");
        query.setPageNum(1);
        query.setPageSize(2);

        SoarPageResult<SoarCapabilityDescriptor> result = factory.page(query, "all");

        assertEquals(3, result.getTotal());
        assertEquals(2, result.getItems().size());
        assertEquals("starter", result.getItems().get(0).getKind());
        assertEquals("soar-starter-web", result.getItems().get(0).getId());
    }

    @Test
    void canRestrictToModulesOnly() {
        SoarCapabilityCatalogFactory factory = new SoarCapabilityCatalogFactory(
                List.of(new SoarStarterDescriptor("soar-starter-web", "Web Starter", "Web support")),
                List.of(new SoarModuleDescriptor("soar-module-job", "Job Module", "Job support", "soar-impl-job"))
        );

        SoarPageResult<SoarCapabilityDescriptor> result = factory.page(new SoarPageQuery(), "module");

        assertEquals(1, result.getTotal());
        assertEquals("module", result.getItems().get(0).getKind());
        assertEquals("soar-module-job", result.getItems().get(0).getId());
    }
}
