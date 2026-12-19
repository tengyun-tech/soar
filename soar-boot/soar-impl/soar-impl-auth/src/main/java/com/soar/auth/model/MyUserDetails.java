package com.soar.auth.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class MyUserDetails implements UserDetails {
    private String userName;
    private String password;
    private String salt;
    private UserPrincipal user;
    private List<MyGrantedAuthority> authorities;

    public MyUserDetails(UserPrincipal user, List<MyGrantedAuthority> authorities) {
        this.userName = user.getUserName();
        this.password = user.getPassword();
        this.salt = user.getSalt();
        this.user = user;
        this.authorities = authorities;
        if (this.authorities == null) {
            this.authorities = new ArrayList<>();
        }
        if (user.isSuperAdmin()) {
            this.authorities.add(new MyGrantedAuthority().permission(0L, "*", "超级权限"));
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.userName;
    }

    public String getSalt() {
        return this.salt;
    }

    public <T extends UserPrincipal> T getUser() {
        return (T) this.user;
    }
}
