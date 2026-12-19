package org.springframework.security.access.expression;

import com.soar.core.exception.NoAuthException;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.Assert;
import org.springframework.util.function.SingletonSupplier;

import java.io.Serializable;
import java.util.Collection;
import java.util.Set;
import java.util.function.Supplier;

public class CustomMethodSecurityExpressionRoot implements SecurityExpressionOperations, MethodSecurityExpressionOperations {
    private Object filterObject;

    private Object returnObject;

    private Object target;
    private AntPathMatcher matcher = new AntPathMatcher();

    @Override
    public void setFilterObject(Object filterObject) {
        this.filterObject = filterObject;
    }

    @Override
    public Object getFilterObject() {
        return this.filterObject;
    }

    @Override
    public void setReturnObject(Object returnObject) {
        this.returnObject = returnObject;
    }

    @Override
    public Object getReturnObject() {
        return this.returnObject;
    }

    public void setThis(Object target) {
        this.target = target;
    }

    @Override
    public Object getThis() {
        return this.target;
    }

    // 自定义方法，可以在安全表达式中使用
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    private final Supplier<Authentication> authentication;

    private AuthenticationTrustResolver trustResolver;

    private RoleHierarchy roleHierarchy;

    private Set<String> roles;

    public static String defaultRolePrefix = "ROLE_";

    /**
     * Allows "permitAll" expression
     */
    public final boolean permitAll = true;

    /**
     * Allows "denyAll" expression
     */
    public final boolean denyAll = false;

    private PermissionEvaluator permissionEvaluator;

    public final String read = "read";

    public final String write = "write";

    public final String create = "create";

    public final String delete = "delete";

    public final String admin = "administration";

    /**
     * Creates a new instance
     *
     * @param authentication the {@link Authentication} to use. Cannot be null.
     */
    public CustomMethodSecurityExpressionRoot(Authentication authentication) {
        this(() -> authentication);
    }

    /**
     * Creates a new instance that uses lazy initialization of the {@link Authentication}
     * object.
     *
     * @param authentication the {@link Supplier} of the {@link Authentication} to use.
     *                       Cannot be null.
     * @since 5.8
     */
    public CustomMethodSecurityExpressionRoot(Supplier<Authentication> authentication) {
        this.authentication = SingletonSupplier.of(() -> {
            Authentication value = authentication.get();
            Assert.notNull(value, "Authentication object cannot be null");
            return value;
        });
    }

    @Override
    public final boolean hasAuthority(String authority) {
        return hasAnyAuthority(authority);
    }

    @Override
    public final boolean hasAnyAuthority(String... authorities) {
        return hasAnyAuthorityName(null, authorities);
    }

    @Override
    public final boolean hasRole(String role) {
        return hasAnyRole(role);
    }

    @Override
    public final boolean hasAnyRole(String... roles) {
        return hasAnyAuthorityName(this.defaultRolePrefix, roles);
    }

    private boolean hasAnyAuthorityName(String prefix, String... roles) {
        Set<String> roleSet = getAuthoritySet();
        for (String role : roles) {
            //比较时忽略大小写
            String defaultedRole = getRoleWithDefaultPrefix(prefix, role).toUpperCase();
            for (String _role : roleSet) {
                if (matcher.match(_role.toUpperCase(), defaultedRole)) {
                    return true;
                }
            }
        }
        if (isAnonymous(getAuthentication())) {
            throw new NoAuthException("未登录");
        }
        return false;
    }

    @Override
    public final Authentication getAuthentication() {
        return this.authentication.get();
    }

    @Override
    public final boolean permitAll() {
        return true;
    }

    @Override
    public final boolean denyAll() {
        return false;
    }

    @Override
    public final boolean isAnonymous() {
        return this.trustResolver.isAnonymous(getAuthentication());
    }

    @Override
    public final boolean isAuthenticated() {
        return this.trustResolver.isAuthenticated(getAuthentication());
    }

    @Override
    public final boolean isRememberMe() {
        return this.trustResolver.isRememberMe(getAuthentication());
    }

    @Override
    public final boolean isFullyAuthenticated() {
        Authentication authentication = getAuthentication();
        return this.trustResolver.isFullyAuthenticated(authentication);
    }

    /**
     * Convenience method to access {@link Authentication#getPrincipal()} from
     * {@link #getAuthentication()}
     *
     * @return
     */
    public Object getPrincipal() {
        return getAuthentication().getPrincipal();
    }

    public void setTrustResolver(AuthenticationTrustResolver trustResolver) {
        this.trustResolver = trustResolver;
    }

    public void setRoleHierarchy(RoleHierarchy roleHierarchy) {
        this.roleHierarchy = roleHierarchy;
    }

    /**
     * <p>
     * Sets the default prefix to be added to {@link #hasAnyRole(String...)} or
     * {@link #hasRole(String)}. For example, if hasRole("ADMIN") or hasRole("ROLE_ADMIN")
     * is passed in, then the role ROLE_ADMIN will be used when the defaultRolePrefix is
     * "ROLE_" (default).
     * </p>
     *
     * <p>
     * If null or empty, then no default role prefix is used.
     * </p>
     *
     * @param defaultRolePrefix the default prefix to add to roles. Default "ROLE_".
     */
    public void setDefaultRolePrefix(String defaultRolePrefix) {
        this.defaultRolePrefix = defaultRolePrefix;
    }

    private Set<String> getAuthoritySet() {
        if (this.roles == null) {
            Collection<? extends GrantedAuthority> userAuthorities = getAuthentication().getAuthorities();
            if (this.roleHierarchy != null) {
                userAuthorities = this.roleHierarchy.getReachableGrantedAuthorities(userAuthorities);
            }
            this.roles = AuthorityUtils.authorityListToSet(userAuthorities);
        }
        return this.roles;
    }

    @Override
    public boolean hasPermission(Object target, Object permission) {
        boolean flag = this.permissionEvaluator.hasPermission(getAuthentication(), target, permission);
        if (!flag) {
            if (isAnonymous(getAuthentication())) {
                throw new NoAuthException("未登录");
            }
        }
        return flag;
    }

    @Override
    public boolean hasPermission(Object targetId, String targetType, Object permission) {
        boolean flag = this.permissionEvaluator.hasPermission(getAuthentication(), (Serializable) targetId, targetType,
                permission);
        if (!flag) {
            if (AnonymousAuthenticationToken.class.isAssignableFrom(getAuthentication().getClass())) {
                throw new NoAuthException("未登录");
            }
        }
        return flag;
    }

    public void setPermissionEvaluator(PermissionEvaluator permissionEvaluator) {
        this.permissionEvaluator = permissionEvaluator;
    }

    /**
     * Prefixes role with defaultRolePrefix if defaultRolePrefix is non-null and if role
     * does not already start with defaultRolePrefix.
     *
     * @param defaultRolePrefix
     * @param role
     * @return
     */
    private static String getRoleWithDefaultPrefix(String defaultRolePrefix, String role) {
        if (role == null) {
            return role;
        }
        if (defaultRolePrefix == null || defaultRolePrefix.length() == 0) {
            return role;
        }
        if (role.startsWith(defaultRolePrefix)) {
            return role;
        }
        return defaultRolePrefix + role;
    }
    public boolean isAnonymous(Authentication authentication) {
        if (authentication == null) {
            return true;
        }
        return AnonymousAuthenticationToken.class.isAssignableFrom(authentication.getClass());
    }
}
