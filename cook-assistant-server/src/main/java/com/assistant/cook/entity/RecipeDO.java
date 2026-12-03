package com.assistant.cook.entity;

import com.assistant.cook.common.entity.AuditBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 菜谱表 DO:菜谱主表,承载简介与补充说明,状态仅草稿/已发布两态(预留 3=下架)。
 */
@Getter
@Setter
@TableName("recipe")
public class RecipeDO extends AuditBaseDO {

    /** 标题 */
    private String title;

    /** 封面图 file_meta.id;草稿期可空 */
    private Long coverFileId;

    /** 简介 */
    private String summary;

    /** 默认份数(几人份) */
    private Integer defaultServing;

    /** 总耗时(分钟) */
    private Integer totalMinutes;

    /** 难度 dict_data.id */
    private Long difficultyId;

    /** 分类 dict_data.id,单选 */
    private Long categoryId;

    /** 补充说明(小贴士) */
    private String tips;

    /** 状态:1=草稿,2=已发布 */
    private Integer status;

    /** 首次发布时间;草稿为 null */
    private LocalDateTime publishTime;
}
