package com.soar.auth.keycloak;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.BearerTokenError;
import org.springframework.security.oauth2.server.resource.BearerTokenErrors;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class KeycloakBearerTokenResolver implements BearerTokenResolver {
    private static final Pattern authorizationPattern = Pattern.compile("^Bearer (?<token>[a-zA-Z0-9-._~+/]+=*)$", 2);
    private static final Pattern tokenPattern = Pattern.compile("^token=(?<token>[a-zA-Z0-9-._~+/]+=*)$", 2);
    private boolean allowFormEncodedBodyParameter = true;
    private boolean allowUriQueryParameter = true;
    private String bearerTokenHeaderName = "Authorization";

    public String resolve(HttpServletRequest request) {
        String token = this.resolveFromAuthorizationHeader(request);
        if(StringUtils.hasText(token)){
            return token;
        }
        token = resolveFromRequestParameters(request);
        if(StringUtils.hasText(token) && this.isParameterTokenSupportedForRequest(request) ){
            return token;
        }
        token = this.resolveFromCookie(request);
        if(StringUtils.hasText(token)){
            return token;
        }
        return "";
    }

    public void setAllowFormEncodedBodyParameter(boolean allowFormEncodedBodyParameter) {
        this.allowFormEncodedBodyParameter = allowFormEncodedBodyParameter;
    }

    public void setAllowUriQueryParameter(boolean allowUriQueryParameter) {
        this.allowUriQueryParameter = allowUriQueryParameter;
    }

    public void setBearerTokenHeaderName(String bearerTokenHeaderName) {
        this.bearerTokenHeaderName = bearerTokenHeaderName;
    }

    private String resolveFromAuthorizationHeader(HttpServletRequest request) {
        String authorization = request.getHeader(this.bearerTokenHeaderName);
        if (!StringUtils.startsWithIgnoreCase(authorization, "bearer")) {
            return null;
        } else {
            Matcher matcher = authorizationPattern.matcher(authorization);
            if (matcher.matches()) {
                return matcher.group("token");
            }
        }
        return "";
    }

    private static String resolveFromRequestParameters(HttpServletRequest request) {
        String[] values = request.getParameterValues("token");
        if (values != null && values.length != 0) {
            if (values.length == 1) {
                return values[0];
            } else {
                BearerTokenError error = BearerTokenErrors.invalidRequest("Found multiple bearer tokens in the request");
                throw new OAuth2AuthenticationException(error);
            }
        } else {
            return null;
        }
    }

    private String resolveFromCookie(HttpServletRequest request) {
        String authorization = request.getHeader("Cookie");
        if(!StringUtils.hasText(authorization)){
            return "";
        }
        Matcher matcher = tokenPattern.matcher(authorization);
        if (matcher.matches()) {
            return matcher.group("token");
        }
        return "";
    }

    private boolean isParameterTokenSupportedForRequest(HttpServletRequest request) {
        return this.allowFormEncodedBodyParameter && "POST".equals(request.getMethod()) || this.allowUriQueryParameter && "GET".equals(request.getMethod());
    }
}
