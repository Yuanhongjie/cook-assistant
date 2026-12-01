package com.assistant.cook.common.wechat;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.errorcode.UserErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * 微信服务端接口客户端:当前仅封装 code2session(登录凭证校验)。
 * 服务端到服务端调用,不受小程序"request 合法域名"配置限制。
 */
@Component
public class WechatApiClient {

    private static final Logger log = LoggerFactory.getLogger(WechatApiClient.class);

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /** code2session 固定授权类型 */
    private static final String GRANT_TYPE = "authorization_code";

    private final WechatProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public WechatApiClient(WechatProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(5_000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    /**
     * @description 调用微信 code2session,code 换取用户身份
     * @param code 小程序端 wx.login() 获得的临时凭证,5 分钟有效且一次性
     * @return openid / unionid
     * @throws BusinessException code 无效(10002)、配置缺失(10001)或接口异常(10003)
     */
    public WxSession code2Session(String code) {
        String body;
        try {
            body = restClient.get()
                    .uri(UriComponentsBuilder.fromHttpUrl(CODE2SESSION_URL)
                            .queryParam("appid", properties.appid())
                            .queryParam("secret", properties.secret())
                            .queryParam("js_code", code)
                            .queryParam("grant_type", GRANT_TYPE)
                            .build().toUri())
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            log.warn("调用微信 code2session 异常: {}", e.getMessage());
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
        if (body == null || body.isBlank()) {
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
        WxCode2SessionResponse resp;
        try {
            // 微信部分接口返回 Content-Type 为 text/plain,RestClient 默认转换器不认,
            // 故取原始字符串后用 ObjectMapper 显式解析
            resp = objectMapper.readValue(body, WxCode2SessionResponse.class);
        } catch (JsonProcessingException e) {
            log.warn("微信 code2session 返回体解析失败: {}", body);
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
        if (resp.errcode() != null && resp.errcode() != 0) {
            log.warn("微信 code2session 返回错误: errcode={}, errmsg={}", resp.errcode(), resp.errmsg());
            if (isCredentialError(resp.errcode())) {
                throw new BusinessException(UserErrorCode.WECHAT_CONFIG_MISSING);
            }
            throw new BusinessException(UserErrorCode.WECHAT_LOGIN_FAILED);
        }
        if (resp.openid() == null || resp.openid().isBlank()) {
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
        return new WxSession(resp.openid(), resp.unionid());
    }

    /** appid/secret 错误类错误码:提示"配置缺失"而非让用户重试 */
    private boolean isCredentialError(int errcode) {
        // 40013=appid 无效, 40125=secret 无效, 41004=缺少 secret
        return errcode == 40013 || errcode == 40125 || errcode == 41004;
    }

    /** code2session 原始返回结构 */
    record WxCode2SessionResponse(String openid, String unionid, String sessionKey, Integer errcode, String errmsg) {
    }

    /** 换取成功后的用户身份 */
    public record WxSession(String openid, String unionid) {
    }
}
