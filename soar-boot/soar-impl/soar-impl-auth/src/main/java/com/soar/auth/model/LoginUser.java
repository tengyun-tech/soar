package com.soar.auth.model;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;

@Data
public class LoginUser implements Serializable {
    private static final long serialVersionID= 1L;
    private String userName;
    private String sessionId;
    private Date loginTime;
    private Date expireTime;
    private String ipaddr;
    private String loginLocation;
    private String browser;
    private String os;
    private String appid;
    private String appType;
    private UserPrincipal user;
    private Collection<? extends GrantedAuthority> authorities;
}
