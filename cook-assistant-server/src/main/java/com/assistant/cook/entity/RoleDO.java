package com.assistant.cook.entity;

import com.assistant.cook.common.entity.CreateBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 角色表实体,对应 role 表;全局权限字典(运行期配置数据),无 sort。
 *
 * <p>表结构:id/code/name/status/remark + 审计列(create_time/create_by/update_time/update_by),
 * 无 is_deleted,故不适用 AuditBaseDO(@TableLogic 会查询不存在的列),
 * 继承 CreateBaseDO 承载 id 与创建列,更新列自声明。默认激活角色由注册模板按 code 指定。</p>
 */
@TableName("role")
@Getter
@Setter
public class RoleDO extends CreateBaseDO {

    /** 角色编码,冒号分层,如 recipe:browse、recipe:manage */
    private String code;

    /** 角色名,如 基础浏览、菜谱管理 */
    private String name;

    /** 状态:1=启用,0=禁用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 最后修改操作者标识;角色由管理员维护,变更时由业务层填充 */
    private Long updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
