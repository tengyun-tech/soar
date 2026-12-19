package com.soar.keycloak.service.impl;

import com.soar.kernel.common.security.SoarSensitiveMasking;
import com.soar.keycloak.config.KeycloakProperties;
import com.soar.keycloak.service.IKeycloakService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakService implements IKeycloakService {

    private final Keycloak keycloakAdminClient;

    private final KeycloakProperties keycloakProperties;

    public KeycloakService(Keycloak keycloakAdminClient, KeycloakProperties keycloakProperties) {
        this.keycloakAdminClient = keycloakAdminClient;
        this.keycloakProperties = keycloakProperties;
    }

    private RealmResource realmResource() {
        return keycloakAdminClient.realm(keycloakProperties.getTargetRealm());
    }

    private UsersResource usersResource() {
        return realmResource().users();
    }

    /**
     * 创建用户
     *
     * @param username  账号
     * @param email     邮箱
     * @param firstName 名
     * @param lastName  姓
     * @param password  密码
     * @return java.lang.String 用户ID
     * @author Tengyun Tech
     */
    public String createUser(String username, String email, String firstName, String lastName, String password) {
        // 检查用户名是否已存在
        UsersResource usersResource = usersResource();
        if (!usersResource.searchByUsername(username, true).isEmpty()) {
            throw new RuntimeException("用户[" + username + "]已经存在");
        }
        if (!usersResource.searchByEmail(email, true).isEmpty()) {
            throw new RuntimeException("邮箱已存在: " + SoarSensitiveMasking.maskEmailAddress(email));
        }
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);

        // 设置初始密码
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setTemporary(false);  // 永久密码
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        user.setCredentials(List.of(credential));

        try (Response response = usersResource().create(user)) {
            if (response.getStatus() == 201) {
                String location = response.getLocation().toString();
                return location.substring(location.lastIndexOf("/") + 1);  // 返回用户 ID
            } else if (response.getStatus() == 409) {
                throw new RuntimeException("账号或邮箱重复");
            } else {
                throw new RuntimeException("创建失败: " + response.getStatus());
            }
        }
    }

    /**
     * 查询用户列表
     *
     * @param pageNo   从1开始
     * @param pageSize 每页数量
     * @param username 账号
     * @return java.util.List<org.keycloak.representations.idm.UserRepresentation>
     * @author Tengyun Tech
     */
    public List<UserRepresentation> listUsers(Integer pageNo, Integer pageSize, String username) {
        if (pageNo == null || pageSize == null || pageNo <= 0 || pageSize <= 0) {
            return usersResource().search(username, false);
        }
        int first = (pageNo - 1) * pageSize;
        return usersResource().search(username, first, pageSize, true);
    }

    /**
     * 更新用户（示例：启用/禁用）
     *
     * @param userId    用户ID
     * @param username  账号
     * @param email     邮箱
     * @param firstName 名
     * @param lastName  姓
     * @param enabled   启用/禁用
     * @author Tengyun Tech
     */
    public void updateUser(String userId, String username, String email, String firstName, String lastName, boolean enabled) {
        try {
            UserRepresentation user = usersResource().get(userId).toRepresentation();
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(enabled);
            usersResource().get(userId).update(user);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("HTTP 409 Conflict")) {
                throw new RuntimeException("账号或邮箱重复");
            }
            throw e;
        }
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @author Tengyun Tech
     */
    public void deleteUser(String userId) {
        usersResource().get(userId).remove();
    }

    /**
     * 分配角色（示例：realm 角色）
     *
     * @param userId   用户ID
     * @param roleName 角色名称
     * @author Tengyun Tech
     */
    public void assignRealmRole(String userId, String roleName) {
        var role = realmResource().roles().get(roleName).toRepresentation();
        usersResource().get(userId).roles().realmLevel().add(List.of(role));
    }

    /**
     * 重置密码
     *
     * @param userId      用户ID
     * @author Tengyun Tech
     */
    @Override
    public void resetPassword(String userId) {
        //校验旧密码
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(keycloakProperties.getDefaultPassword());
        credential.setTemporary(false);
        credential.setType("password");
        usersResource().get(userId).resetPassword(credential);
    }

    /**
     * 修改密码
     *
     * @param token       用户token
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @author Tengyun Tech
     */
    @Override
    public void modifyPassword(String token, String oldPassword, String newPassword) {
        RestTemplate rest = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("currentPassword", oldPassword);
        body.put("newPassword", newPassword);
        body.put("confirmation", newPassword);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        String url = keycloakProperties.getServerUrl() + "/realms/" + keycloakProperties.getTargetRealm() + "/account/credentials/password";

        try {
            rest.postForEntity(url, request, Void.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                // 解析错误体，判断是旧密码错还是策略不符
                throw new BadRequestException("密码修改失败：" + e.getResponseBodyAsString());
            }
            throw e;
        }
    }

    /**
     * 查询角色列表
     *
     * @param pageNo   页码，从1开始
     * @param pageSize 页大小
     * @param roleName 角色名称
     * @return java.util.List<org.keycloak.representations.idm.RoleRepresentation>
     * @author Tengyun Tech
     */
    public List<RoleRepresentation> realmRoleList(Integer pageNo, Integer pageSize, String roleName) {
        if (pageNo == null || pageSize == null || pageNo <= 0 || pageSize <= 0) {
            return realmResource().roles().list(roleName, true);
        }
        return realmResource().roles().list(roleName, (pageNo - 1) * pageSize, pageSize, true);
    }

    /**
     * 创建Realm角色
     *
     * @param roleName    角色名称
     * @param description 角色描述
     * @param attrs       属性
     * @return org.keycloak.representations.idm.RoleRepresentation
     * @author Tengyun Tech
     */
    public RoleRepresentation createRealmRole(String roleName, String description, Map<String, List<String>> attrs) {
        try {
            var role = new RoleRepresentation();
            role.setName(roleName);
            role.setClientRole(true);
            role.setDescription(description);
            role.setAttributes(attrs);
            realmResource().roles().create(role);
            return role;
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("HTTP 409 Conflict")) {
                throw new RuntimeException("角色名称重复");
            }
            throw e;
        }
    }

    /**
     * 删除Realm角色
     *
     * @param roleName 角色名称
     * @author Tengyun Tech
     */
    @Override
    public void deleteRealmRole(String roleName) {
        realmResource().roles().deleteRole(roleName);
    }
}
