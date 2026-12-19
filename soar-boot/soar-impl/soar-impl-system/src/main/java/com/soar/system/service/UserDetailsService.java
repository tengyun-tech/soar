package com.soar.system.service;

import com.soar.auth.model.MyGrantedAuthority;
import com.soar.auth.model.MyUserDetails;
import com.soar.auth.service.UserService;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysMenu;
import com.soar.system.domain.SysRole;
import com.soar.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsService implements UserService {
    private final ISysUserService sysUserService;
    private final ISysRoleService sysRoleService;
    private final ISysMenuService sysMenuService;

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        SysUser user = sysUserService.selectByUserName(userName);
        if (user == null || user.getDelFlag() == 1) {
            throw new RuntimeException("账号不存在");
        }
        return new MyUserDetails(user, user.isSuperAdmin() ? null : getAuthorities(user.getId(), user.isSuperAdmin()));
    }

    /**
     * 获取用户的权限信息
     *
     * @param userId 用户ID
     * @return java.util.List<com.soar.auth.model.MyGrantedAuthority>
     * @author Tengyun Tech
     */
    public List<MyGrantedAuthority> getAuthorities(Long userId, boolean isAdmin) {
        List<SysRole> roles = sysRoleService.selectByUserId(userId);
        log.info("当前角色：{}", roles);
        List<SysMenu> menus = sysMenuService.permissionsByUser(userId);
        log.info("当前菜单：{}", menus);
        //查询角色
        List<MyGrantedAuthority> authorities = new ArrayList<>();
        for (SysRole role : roles) {
            authorities.add(new MyGrantedAuthority().role(role.getId(), role.getRoleKey(), role.getRoleName()));
            if (role.getRoleKey().equalsIgnoreCase("admin")) {
                isAdmin = true;
            }
        }
        if (isAdmin) {
            authorities.add(new MyGrantedAuthority().permission(0L, "*:*:*", "all"));
        } else {
            //查询权限信息
            for (SysMenu menu : menus) {
                if (!StringUtils.isEmpty(menu.getPerms())) {
                    authorities.add(new MyGrantedAuthority().permission(menu.getId(), menu.getPerms(), menu.getMenuName()));
                }
            }
        }
        return authorities;
    }

    @Override
    public UserDetails loadOrCreateUser(String externalId, String username, String name, String email) {
        externalId = StringUtils.trimUUID(externalId);
        SysUser user = sysUserService.selectByUserName(username);
        if (user == null) {
            //创建用户
            user = sysUserService.newUser(externalId, username, name, email);
        }
        if(user == null) {
            throw new UsernameNotFoundException(username);
        }
        return new MyUserDetails(user, user.isSuperAdmin() ? null : getAuthorities(user.getId(), user.isSuperAdmin()));
    }
}
