package com.campus.lostfound.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 生成 token
     *
     * @param userId 用户ID
     * @param roles  用户角色，多个角色用逗号分隔
     * @return token 字符串
     */
    public String generateToken(Long userId, String roles) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("roles", roles);
        return createToken(claims);
    }

    /**
     * 从 token 中提取用户 ID
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Object userId = claims.get("userId");
            if (userId instanceof Integer) {
                return ((Integer) userId).longValue();
            }
            return (Long) userId;
        } catch (Exception e) {
            log.error("从 token 中提取 userId 失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 token 中提取角色
     */
    public String getRolesFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return (String) claims.get("roles");
        } catch (Exception e) {
            log.error("从 token 中提取 roles 失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证 token 是否有效
     *
     * @param token token 字符串
     * @return true 有效，false 无效
     */
    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);
            return true;
        } catch (SignatureException e) {
            log.error("无效的 JWT 签名: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("无效的 JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token 已过期: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("不支持的 JWT token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT token 字符串为空: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 创建 token
     */
    private String createToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    /**
     * 从 token 中解析 Claims
     */
    private Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

}
