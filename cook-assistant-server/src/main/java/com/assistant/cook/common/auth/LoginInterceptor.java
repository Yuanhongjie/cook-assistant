package com.assistant.cook.common.auth;

import com.assistant.cook.common.dto.LoginUser;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.common.result.CommonErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 登录拦截器:校验 Authorization: Bearer &lt;token&gt;,通过后写入 UserContext。
 *
 * <p>失败响应与全局异常约定一致:HTTP 状态 200,由 body 中 code=401 表达未登录,
 * 小程序端 request 封装统一判断 code 触发重登。</p>
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    public LoginInterceptor(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = resolveToken(request);
        if (token == null) {
            return reject(response);
        }
        try {
            Claims claims = jwtTokenProvider.parse(token);
            Long userId = claims.get(JwtTokenProvider.CLAIM_USER_ID, Long.class);
            if (userId == null) {
                return reject(response);
            }
            Long activeRoleId = claims.get(JwtTokenProvider.CLAIM_ACTIVE_ROLE_ID, Long.class);
            UserContext.set(new LoginUser(userId, activeRoleId));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return reject(response);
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

    private boolean reject(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(CommonErrorCode.UNAUTHORIZED)));
        return false;
    }
}
