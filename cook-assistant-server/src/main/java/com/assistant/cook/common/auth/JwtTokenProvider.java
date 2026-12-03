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
 * <p>claims 携带 userId 与 activeIdentityId:userId 为恒定身份锚点(业务写操作直接输入),
 * activeIdentityId 为当前激活身份(权限查库入口);切换身份时重新签发 token。</p>
 */
@Component
public class JwtTokenProvider {

    /** claim 名:用户 id */
    public static final String CLAIM_USER_ID = "userId";

    /** claim 名:当前激活身份 id */
    public static final String CLAIM_ACTIVE_IDENTITY_ID = "activeIdentityId";

    private final SecretKey key;
    private final long expireMillis;

    public JwtTokenProvider(JwtProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.expireMillis = properties.expireHours() * 3600_000L;
    }

    /**
     * @description 签发 token,claims 携带 userId 与 activeIdentityId
     * @param userId           用户 id
     * @param activeIdentityId 当前激活身份 id,未分配身份时可传 null
     * @return 签名后的 JWT 字符串
     */
    public String createToken(long userId, Long activeIdentityId) {
        Date now = new Date();
        return Jwts.builder()
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ACTIVE_IDENTITY_ID, activeIdentityId)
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
