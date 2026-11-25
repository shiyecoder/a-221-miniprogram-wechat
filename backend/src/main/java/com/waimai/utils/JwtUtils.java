package com.waimai.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 用于生成、解析和验证 JWT Token
 */
@Component
public class JwtUtils {

    /** JWT 密钥，从配置文件读取 */
    @Value("${jwt.secret}")
    private String secret;

    /** JWT 过期时间（毫秒），从配置文件读取 */
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        // 确保密钥长度满足 HMAC-SHA256 要求（至少32字节）
        byte[] paddedKey = new byte[Math.max(32, keyBytes.length)];
        System.arraycopy(keyBytes, 0, paddedKey, 0, keyBytes.length);
        return Keys.hmacShaKeyFor(paddedKey);
    }

    /**
     * 生成 JWT Token
     * @param userId 用户ID
     * @param username 用户名
     * @param roleId 角色ID
     * @return JWT Token 字符串
     */
    public String generateToken(Long userId, String username, Long roleId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roleId", roleId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 生成微信用户 Token
     * @param wxUserId 微信用户ID
     * @param phone 手机号
     * @return JWT Token 字符串
     */
    public String generateWxToken(Long wxUserId, String phone) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("wxUserId", wxUserId);
        claims.put("phone", phone);
        claims.put("type", "wx");

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(phone)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析 JWT Token，获取 Claims
     * @param token JWT Token 字符串
     * @return Claims 对象
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从 Token 中获取用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从 Token 中获取微信用户ID
     */
    public Long getWxUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("wxUserId", Long.class);
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * 从 Token 中获取角色ID
     */
    public Long getRoleId(String token) {
        Claims claims = parseToken(token);
        return claims.get("roleId", Long.class);
    }

    /**
     * 判断是否为微信用户 Token
     */
    public boolean isWxToken(String token) {
        Claims claims = parseToken(token);
        return "wx".equals(claims.get("type", String.class));
    }

    /**
     * 验证 Token 是否有效（未过期）
     * @param token JWT Token 字符串
     * @return true-有效，false-无效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
