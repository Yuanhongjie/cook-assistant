package com.assistant.cook.common.auth;

import com.assistant.cook.common.dto.LoginUser;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.CommonErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器:校验 Authorization: Bearer &lt;token&gt;,通过后写入 UserContext。
 *
 * <p>校验失败只负责抛 BusinessException,响应由全局异常处理器统一输出:
 * HTTP 状态 200,body 中 code=401 表达未登录,小程序端 request 封装统一判断 code 触发重登。</p>
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;

    public LoginInterceptor(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = resolveToken(request);
        if (token == null) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
        try {
            Claims claims = jwtTokenProvider.parse(token);
            Long userId = claims.get(JwtTokenProvider.CLAIM_USER_ID, Long.class);
            if (userId == null) {
                throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
            }
            Long activeIdentityId = claims.get(JwtTokenProvider.CLAIM_ACTIVE_IDENTITY_ID, Long.class);
            UserContext.set(new LoginUser(userId, activeIdentityId));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(AUTH_HEADER);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        String token = header.substring(BEARER_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }
}
