package com.soar.keycloak.controller;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.core.page.PageInfo;
import com.soar.keycloak.service.IKeycloakService;
import org.junit.jupiter.api.Test;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KeycloakControllerTest {

    private final IKeycloakService keycloakService = mock(IKeycloakService.class);

    @Test
    void userEndpointsUseTypedResponses() {
        UserRepresentation user = new UserRepresentation();
        user.setId("u-1");
        user.setUsername("alice");

        when(keycloakService.createUser("alice", "alice@example.com", "Alice", "Zhang", "pwd"))
                .thenReturn("u-1");
        when(keycloakService.listUsers(2, 10, "alice")).thenReturn(List.of(user));

        TestableKeycloakController controller = new TestableKeycloakController(keycloakService, pageInfo(2, 10));

        TypedResult<String> add = controller.userAdd("alice", "alice@example.com", "Alice", "Zhang", "pwd");
        TypedResult<List<Map<String, Object>>> list = controller.userList("alice");
        TypedResult<Void> remove = controller.userRemove("u-1");
        TypedResult<Void> assign = controller.userAssignRealmRole("u-1", "admin");
        Map<String, Object> listedUser = list.getData().get(0);

        assertThat(add.getCode()).isZero();
        assertThat(add.getData()).isEqualTo("u-1");

        assertThat(list.getCode()).isZero();
        assertThat(listedUser).containsEntry("id", "u-1").containsEntry("username", "alice");

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getData()).isNull();

        assertThat(assign.getCode()).isZero();
        assertThat(assign.getData()).isNull();

        verify(keycloakService).deleteUser("u-1");
        verify(keycloakService).assignRealmRole("u-1", "admin");
    }

    @Test
    void passwordAndRealmRoleEndpointsCoverSuccessAndFailurePaths() {
        RoleRepresentation role = new RoleRepresentation();
        role.setName("admin");
        role.setDescription("管理员");
        role.setAttributes(Map.of("scope", List.of("system")));

        doThrow(new IllegalStateException("modify failed"))
                .when(keycloakService).modifyPassword("token-1", "old", "new");
        doThrow(new IllegalArgumentException("reset failed"))
                .when(keycloakService).resetPassword("u-1");
        when(keycloakService.realmRoleList(1, 20, "admin")).thenReturn(List.of(role));
        when(keycloakService.createRealmRole("admin", "管理员", Map.of("scope", List.of("system"))))
                .thenReturn(role);

        TestableKeycloakController controller = new TestableKeycloakController(keycloakService, pageInfo(1, 20));

        TypedResult<Void> passwordModify = controller.passwordModify("token-1", "old", "new");
        TypedResult<Void> passwordReset = controller.passwordReset("u-1");
        TypedResult<List<Map<String, Object>>> roleList = controller.realmRoleList("admin");
        TypedResult<Map<String, Object>> roleAdd = controller.realmRoleAdd(
                "admin",
                "管理员",
                "{\"scope\":[\"system\"]}"
        );
        TypedResult<Void> roleRemove = controller.realmRoleRemove("admin");
        Map<String, Object> listedRole = roleList.getData().get(0);

        assertThat(passwordModify.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(passwordModify.getMsg()).isEqualTo("modify failed");

        assertThat(passwordReset.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(passwordReset.getMsg()).isEqualTo("reset failed");

        assertThat(roleList.getCode()).isZero();
        assertThat(listedRole).containsEntry("name", "admin").containsEntry("description", "管理员");

        assertThat(roleAdd.getCode()).isZero();
        assertThat(roleAdd.getData()).containsEntry("name", "admin").containsEntry("description", "管理员");

        assertThat(roleRemove.getCode()).isZero();
        assertThat(roleRemove.getData()).isNull();

        verify(keycloakService).deleteRealmRole("admin");
    }

    private PageInfo pageInfo(int pageNum, int pageSize) {
        PageInfo pageInfo = new PageInfo();
        pageInfo.setPageNum(pageNum);
        pageInfo.setPageSize(pageSize);
        return pageInfo;
    }

    static class TestableKeycloakController extends KeycloakController {
        private final PageInfo pageInfo;

        TestableKeycloakController(IKeycloakService keycloakService, PageInfo pageInfo) {
            super(keycloakService);
            this.pageInfo = pageInfo;
        }

        @Override
        protected PageInfo buildPageRequest() {
            return pageInfo;
        }
    }
}
