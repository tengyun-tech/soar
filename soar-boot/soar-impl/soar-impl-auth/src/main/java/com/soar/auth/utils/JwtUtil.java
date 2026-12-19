package com.soar.auth.utils;

import com.alibaba.nacos.common.utils.UuidUtils;
import com.soar.auth.model.LoginUser;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JwtUtil {
    private final static String SECRET_KEY = "wLbAdSv8KhcEoFoyXB2smR7XGIRGFuag"; // 密钥
    private final static long EXPIRATION_TIME = 1000 * 60 * 60 * 24 * 10; // 10小时

    private static SecretKey secretKey = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    public static String generateToken(String userName) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userName);
    }

    public static String generateToken(LoginUser user) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, user.getUserName());
    }

    private static String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .id(UuidUtils.generateUuid())
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey)
                .compact();
    }

    public static String getUsername(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return null;
        }
        return claims.getSubject();
    }

    public static String getId(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return null;
        }
        return claims.getId();
    }

    public static boolean isTokenValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (ExpiredJwtException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

    private static boolean isTokenExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return true;
        }
        return claims.getExpiration().before(new Date());
    }

    private static Claims parseToken(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        JwtParser parser = Jwts.parser().verifyWith(secretKey)// 设置密钥
                .build();
        try {
            Jws<Claims> jws = parser.parseSignedClaims(token);
            Claims claims = jws.getPayload();
            return claims;
        } catch (Exception e) {
            //log.error("token无法解码：" + token, e.getMessage());
            return null;
        }
    }
}
