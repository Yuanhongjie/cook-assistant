package com.assistant.cook.common.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 签发与解析。
 *
 * <p>claims 携带 userId 与 activeRoleId(RBAC 的 Active Role 概念):
 * 多角色用户切换身份时重新签发 token,而非把所有角色权限做并集。</p>
 */
@Component
public class JwtTokenProvider {

    /** claim 名:用户 id */
    public static final String CLAIM_USER_ID = "userId";

    /** claim 名:当前激活角色 id */
    public static final String CLAIM_ACTIVE_ROLE_ID = "activeRoleId";

    private final SecretKey key;
    private final long expireMillis;

    public JwtTokenProvider(JwtProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.expireMillis = properties.expireHours() * 3600_000L;
    }

    /**
     * @description 签发 token,claims 携带 userId 与 activeRoleId
     * @param userId       用户 id
     * @param activeRoleId 当前激活角色 id,微信注册未分配角色时可传 null
     * @return 签名后的 JWT 字符串
     */
    public String createToken(long userId, Long activeRoleId) {
        Date now = new Date();
        return Jwts.builder()
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ACTIVE_ROLE_ID, activeRoleId)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expireMillis))
                .signWith(key)
                .compact();
    }

    /**
     * @description 解析并校验签名与有效期
     * @return token 载荷 claims
     * @throws io.jsonwebtoken.JwtException 子类:token 非法、被篡改或过期
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
