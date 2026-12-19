package com.soar.auth.service;

import com.soar.auth.model.MyGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {

    UserDetails loadOrCreateUser(String externalId, String username, String name, String email);
    List<MyGrantedAuthority> getAuthorities(Long userId, boolean isAdmin);
}
