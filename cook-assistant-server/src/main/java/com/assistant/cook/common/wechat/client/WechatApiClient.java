package com.assistant.cook.common.wechat.client;

import com.assistant.cook.common.dto.WxCode2SessionResponse;
import com.assistant.cook.common.dto.WxSession;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.wechat.WechatProperties;
import com.assistant.cook.errorcode.UserErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

import java.util.List;
import java.util.Set;

/**
 * 微信服务端接口客户端:HTTP 对接微信 code2session(登录凭证校验)。
 * 服务端到服务端调用,不受小程序"request 合法域名"配置限制。
 */
@Slf4j
@Component
public class WechatApiClient {

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /** code2session 固定授权类型 */
    private static final String GRANT_TYPE = "authorization_code";

    /** 全局返回码:appid 缺失,见微信官方文档"全局返回码说明" */
    private static final int ERRCODE_APPID_MISSING = 41002;

    /** 全局返回码:appid 无效 */
    private static final int ERRCODE_APPID_INVALID = 40013;

    /** 全局返回码:appsecret 无效 */
    private static final int ERRCODE_APPSECRET_INVALID = 40125;

    /** 全局返回码:appsecret 缺失 */
    private static final int ERRCODE_APPSECRET_MISSING = 41004;

    /** 凭证类错误码集合(appid/secret 缺失或无效),命中时提示"配置缺失"而非让用户重试 */
    private static final Set<Integer> CREDENTIAL_ERROR_CODES = Set.of(
            ERRCODE_APPID_MISSING, ERRCODE_APPID_INVALID,
            ERRCODE_APPSECRET_INVALID, ERRCODE_APPSECRET_MISSING);

    private final WechatProperties properties;
    private final RestClient restClient;

    public WechatApiClient(WechatProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        // 微信接口返回 Content-Type 为 text/plain,默认 Jackson 转换器只认 application/json,
        // 故追加一个同时支持 text/plain 的转换器,使 RestClient 能按目标类型自动解析
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setSupportedMediaTypes(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN));
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(5_000);
        this.restClient = builder
                .requestFactory(factory)
                .messageConverters(converters -> converters.add(converter))
                .build();
    }

    /**
     * 调用微信 code2session,code 换取用户身份
     * @param code 小程序端 wx.login() 获得的临时凭证,5 分钟有效且一次性
     * @return openid / unionid
     * @throws BusinessException code 无效(10002)、配置缺失(10001)或接口异常(10003)
     */
    public WxSession code2Session(String code) {
        String url = UriComponentsBuilder.fromUriString(CODE2SESSION_URL)
                .queryParam("appid", properties.appid())
                .queryParam("secret", properties.secret())
                .queryParam("js_code", code)
                .queryParam("grant_type", GRANT_TYPE)
                .build().toUriString();
        WxCode2SessionResponse resp = getForObject(url);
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

    /**
     * GET 调用微信 code2session 并解析返回体。
     * 转换由 RestClient 的消息转换器完成(已配置支持 text/plain 的 Jackson 转换器),
     * 网络/解析异常统一归为 10003;将来新增其他微信接口时,再按需泛型化本方法。
     */
    private WxCode2SessionResponse getForObject(String url) {
        try {
            return restClient.get()
                    .uri(URI.create(url))
                    .retrieve()
                    .body(WxCode2SessionResponse.class);
        } catch (Exception e) {
            log.warn("调用微信接口异常: url={}, error={}", url, e.getMessage());
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
    }

    /** 判断是否凭证类错误(appid/secret 缺失或无效) */
    private boolean isCredentialError(int errcode) {
        return CREDENTIAL_ERROR_CODES.contains(errcode);
    }
}
