package com.soar.auth;

import com.soar.auth.keycloak.KeycloakBearerTokenResolver;
import com.soar.auth.keycloak.KeycloakJwtAuthenticationConverter;
import com.soar.auth.filter.JwtFilter;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.model.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import com.soar.auth.security.CustomPermissionEvaluator;
import org.springframework.security.access.expression.method.CustomMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.parameters.CustomParameterNameDiscoverer;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {

    private final JwtFilter jwtFilter;
    private final JwtProperties jwtProperties;
    private final ObjectProvider<UserDetailsService> userDetailsService;
    private final CustomPermissionEvaluator customPermissionEvaluator;
    private final ObjectProvider<KeycloakJwtAuthenticationConverter> keycloakJwtAuthenticationConverter;
    private final KeycloakBearerTokenResolver keycloakBearerTokenResolver;
    private final String[] WHITE_LIST = new String[]{
            "/auth", "/login", "/loginTest", "/logout", "/logon/**", "/common/**", "/system/dict/list", "/system/config/code/**", "/doc.html", "/webjars/**",
            "/v3/api-docs/**", "/kaptcha/**", "/error", "/system/area/tree", "/file/**", "/ws/**"};

    @Value("${spring.security.frame-options:sameOrigin}")
    private String frameOptions;

    @Value("${spring.security.csrf.disabled:true}")
    private boolean csrfDisabled;

    @Value("${spring.security.oauth2.resourceserver.jwt.enabled:false}")
    private boolean jwtEnabled;

    private String[] getWhiteList() {
        String whiteStr = jwtProperties.getWhiteList();
        List<String> whiteList = new ArrayList<>(Arrays.stream(WHITE_LIST).toList());
        if (!StringUtils.isEmpty(whiteStr)) {
            String[] arr = whiteStr.split(",");
            whiteList.addAll(List.of(arr));
        }
        return whiteList.toArray(new String[]{});
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.headers(headerCustomizer -> headerCustomizer.frameOptions(config -> {
            if ("sameOrigin".equals(frameOptions)) config.sameOrigin();
            else config.disable();
        }));
        if (csrfDisabled) {
            http.csrf(AbstractHttpConfigurer::disable);
        }
        HttpSecurity httpSecurity =
                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                .requestMatchers(getWhiteList()).permitAll()  // 放行认证接口
                                .anyRequest().authenticated()
                        ).formLogin(form -> form.disable())
                        .logout(out -> out.disable())
                        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        if (!jwtEnabled) {
            httpSecurity.authenticationProvider(authenticationProvider())
                    .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        } else {
            var converter = keycloakJwtAuthenticationConverter.getObject();
            httpSecurity.oauth2ResourceServer(oauth2 -> oauth2.bearerTokenResolver(keycloakBearerTokenResolver).jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
        }

        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.ignoring().requestMatchers(getWhiteList());
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 调用 loadUserByUsername 获得 UserDetail 信息，在 AbstractUserDetailsAuthenticationProvider 里执行用户状态检查
     *
     * @return
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider() {
            @Override
            protected void additionalAuthenticationChecks(UserDetails userDetails, UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
                if (MyUserDetails.class.isAssignableFrom(userDetails.getClass())) {
                    super.additionalAuthenticationChecks(userDetails, new UsernamePasswordAuthenticationToken(authentication.getPrincipal(), authentication.getCredentials() + ((MyUserDetails) userDetails).getSalt()));
                } else {
                    super.additionalAuthenticationChecks(userDetails, authentication);
                }
            }
        };
        // DaoAuthenticationProvider 从自定义的 userDetailsService.loadUserByUsername 方法获取 UserDetails
        authProvider.setUserDetailsService(userDetailsService.getIfAvailable(() -> username -> {
            throw new UsernameNotFoundException("No UserDetailsService is configured");
        }));
        // 设置密码编辑器
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public MethodSecurityExpressionHandler expressionHandler() {
        DefaultMethodSecurityExpressionHandler handler = new CustomMethodSecurityExpressionHandler();
        handler.setPermissionEvaluator(customPermissionEvaluator);
        handler.setParameterNameDiscoverer(new CustomParameterNameDiscoverer(RequestParam.class.getName()));
        return handler;
    }
}
