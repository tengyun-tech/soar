package com.soar.auth.keycloak;

import com.soar.auth.model.LoginUser;
import com.soar.auth.model.MyGrantedAuthority;
import com.soar.auth.model.MyUserDetails;
import com.soar.auth.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final UserService userService;
    public KeycloakJwtAuthenticationConverter(UserService userService) {
        this.userService = userService;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // 提取 Keycloak 的 sub（用户唯一ID）
        String keycloakSub = jwt.getSubject();  // sub 就是 subject

        // 提取用户名、email 等（可选）
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        String familyName = jwt.getClaimAsString("family_name");
        String givenName = jwt.getClaimAsString("given_name");
        String name = familyName + givenName;
        String appid = jwt.getClaimAsString("azp");
        // 根据 sub 查找或创建子系统本地用户
        UserDetails userDetails = userService.loadOrCreateUser(keycloakSub, username, name, email);

        MyUserDetails myUserDetails = (MyUserDetails)userDetails;
        // 提取角色（realm roles + client roles）
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        List<MyGrantedAuthority> authorities1 = userService.getAuthorities(myUserDetails.getUser().getId(), myUserDetails.getUser().isSuperAdmin());
        authorities.addAll(authorities1);
        // 创建自定义 Authentication，携带本地用户实体
        return new JwtAuthenticationToken(jwt, authorities, userDetails.getUsername()) {
            // 扩展 principal 为本地用户对象
            @Override
            public Object getPrincipal() {
                myUserDetails.getUser().setPasswordLevel(true);
                LoginUser loginUser = new LoginUser();
                loginUser.setUser(myUserDetails.getUser());
                loginUser.setUserName(myUserDetails.getUsername());
                loginUser.setAppid(appid);
                loginUser.setAuthorities(authorities);
                log.info("当前用户：{}", loginUser);
                return loginUser;  // 关键！Controller 中可以直接 @AuthenticationPrincipal 获取
            }
        };
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        // realm roles
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        Collection<String> realmRoles = realmAccess != null ? (Collection<String>) realmAccess.get("roles") : Collections.emptyList();

        // client roles（替换为你的 client-id）
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        Collection<String> clientRoles = Collections.emptyList();
        String clientId = jwt.getClaimAsString("azp");
        if (resourceAccess != null && resourceAccess.containsKey(clientId)) {
            Map<String, Object> client = (Map<String, Object>) resourceAccess.get(clientId);
            clientRoles = (Collection<String>) client.get("roles");
        }

        return Stream.concat(realmRoles.stream(), clientRoles.stream())
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

    }
}
