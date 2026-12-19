package com.soar.keycloak.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soar.auth.controller.SecurityController;
import com.soar.common.model.TypedResult;
import com.soar.core.page.PageInfo;
import com.soar.core.page.PapeHelper;
import com.soar.keycloak.service.IKeycloakService;
import com.soar.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Keycloak用户管理")
@RestController
@RequestMapping("/keycloak")
@RequiredArgsConstructor
@Slf4j
public class KeycloakController extends SecurityController {
    private final IKeycloakService keycloakService;

    @Operation(summary = "创建用户", parameters = {@Parameter(name = "username", description = "账号"), @Parameter(name = "email", description = "邮箱"), @Parameter(name = "firstName", description = "名"), @Parameter(name = "lastName", description = "姓"), @Parameter(name = "password", description = "密码"),})
    @PostMapping("/user/add")
    public TypedResult<String> userAdd(String username, String email, String firstName, String lastName, String password) {
        String userId = keycloakService.createUser(username, email, firstName, lastName, password);
        return TypedResult.success(userId);
    }

    @Operation(summary = "查询用户列表", parameters = {@Parameter(name = "username", description = "账号")})
    @PostMapping("/user/list")
    public TypedResult<List<Map<String, Object>>> userList(@RequestParam(required = false) String username) {
        PageInfo pageInfo = buildPageRequest();
        return TypedResult.success(keycloakService.listUsers(pageInfo.getPageNum(), pageInfo.getPageSize(), username)
                .stream()
                .map(this::toMap)
                .toList());
    }

    @Operation(summary = "删除用户", parameters = {@Parameter(name = "userId", description = "用户ID")})
    @DeleteMapping("/user/remove")
    public TypedResult<Void> userRemove(String userId) {
        keycloakService.deleteUser(userId);
        return TypedResult.success((Void) null);
    }

    @Operation(summary = "分配Realm角色", parameters = {
            @Parameter(name = "userId", description = "用户ID"),
            @Parameter(name = "roleName", description = "角色名称")
    })
    @PostMapping("/user/realmrole/assign")
    public TypedResult<Void> userAssignRealmRole(String userId, String roleName) {
        keycloakService.assignRealmRole(userId, roleName);
        return TypedResult.success((Void) null);
    }

    @Operation(summary = "修改密码")
    @PostMapping("/user/password/modify")
    public TypedResult<Void> passwordModify(String token, String oldPassword, String newPassword) {
        try {
            keycloakService.modifyPassword(token, oldPassword, newPassword);
            return TypedResult.success((Void) null);
        } catch (Exception e) {
            return TypedResult.error(e.getMessage(), null);
        }
    }

    @Operation(summary = "重置密码")
    @PostMapping("/user/password/reset")
    public TypedResult<Void> passwordReset(String userId) {
        try {
            keycloakService.resetPassword(userId);
            return TypedResult.success((Void) null);
        } catch (Exception e) {
            return TypedResult.error(e.getMessage(), null);
        }
    }

    @Operation(summary = "查询Realm角色列表", parameters = {
            @Parameter(name = "roleName", description = "角色名称")
    })
    @PostMapping("/realmrole/list")
    public TypedResult<List<Map<String, Object>>> realmRoleList(@RequestParam(required = false) String roleName) {
        PageInfo pageInfo = buildPageRequest();
        return TypedResult.success(keycloakService.realmRoleList(pageInfo.getPageNum(), pageInfo.getPageSize(), roleName)
                .stream()
                .map(this::toMap)
                .toList());
    }

    @Operation(summary = "创建Realm角色", parameters = {
            @Parameter(name = "roleName", description = "角色名称"),
            @Parameter(name = "description", description = "角色描述"),
            @Parameter(name = "attrs", description = "属性")
    })
    @PostMapping("/realmrole/add")
    public TypedResult<Map<String, Object>> realmRoleAdd(String roleName, String description, String attrs) {
        Map<String, List<String>> attrsMap = null;
        if (!StringUtils.isEmpty(attrs)) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                attrsMap = mapper.readValue(attrs, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("解析属性失败：{}", attrs, e);
            }
        }
        return TypedResult.success(toMap(keycloakService.createRealmRole(roleName, description, attrsMap)));
    }

    @Operation(summary = "删除Realm角色", parameters = {
            @Parameter(name = "roleName", description = "角色名称")
    })
    @DeleteMapping("/realmrole/remove")
    public TypedResult<Void> realmRoleRemove(String roleName) {
        keycloakService.deleteRealmRole(roleName);
        return TypedResult.success((Void) null);
    }

    protected PageInfo buildPageRequest() {
        return PapeHelper.buildPageRequest();
    }

    protected Map<String, Object> toMap(Object source) {
        return new ObjectMapper().convertValue(source, new TypeReference<>() {
        });
    }
}
