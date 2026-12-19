package com.soar.auth.model;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.security.access.expression.CustomMethodSecurityExpressionRoot;
import org.springframework.security.core.GrantedAuthority;

@Accessors(chain = true)
@Data
public class MyGrantedAuthority implements GrantedAuthority {
    private Long id;
    private String authority;
    private String name;

    @Override
    public String getAuthority() {
        return authority;
    }

    public MyGrantedAuthority role(Long id, String role, String name) {
        this.id = id;
        this.authority = CustomMethodSecurityExpressionRoot.defaultRolePrefix + role;
        this.name = name;
        return this;
    }

    public MyGrantedAuthority permission(Long id, String permission, String name) {
        this.id = id;
        this.authority = permission;
        this.name = name;
        return this;
    }
}
