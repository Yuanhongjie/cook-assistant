package com.assistant.cook.service;

import com.assistant.cook.entity.UserWechatDO;

/**
 * 微信绑定服务:user_wechat 单表读写,收敛对 UserWechatMapper 的直接访问。
 */
public interface UserWechatService {

    /**
     * @description 按 (appid, openid) 查绑定
     * @return 绑定记录;不存在时为 null
     */
    UserWechatDO findBinding(String appid, String openid);

    /**
     * @description 插入绑定;(appid, openid) 撞唯一键时回查已有绑定返回,
     *              用于并发首登同一 openid 的兜底
     * @return 生效的绑定记录(新建的或并发方已创建的)
     * @throws BusinessException 并发冲突且回查无记录时抛出
     */
    UserWechatDO createBinding(Long userId, String appid, String openid, String unionid);
}
