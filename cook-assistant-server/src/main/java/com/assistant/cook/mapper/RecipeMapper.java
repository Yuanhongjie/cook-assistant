package com.assistant.cook.mapper;

import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.entity.RecipeDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 菜谱表 Mapper。列表分页 SQL 落 resources/mapper/RecipeMapper.xml,直出列表摘要 DTO;
 * 共享投影为列表出参最小集,不含 tips 大字段;作者昵称经默认启用身份(status=1)join 带出,
 * 身份禁用或缺失时昵称为 null,由前端兜底展示;tags 不在 SQL 内,由 service 批量组装。
 */
@Mapper
public interface RecipeMapper extends BaseMapper<RecipeDO> {

    /**
     * 分页查询已发布菜谱:分类/难度精确过滤、标题模糊匹配,发布时间倒序;
     * limit/offset 与 total 由分页插件按首参 Page 拦截回填
     * @param status 发布状态取值,由调用方传枚举值,避免 SQL 内硬编码魔法值
     * @return 当前页列表摘要(tags 为 null,由 service 组装;total 已由分页插件回填)
     */
    Page<RecipeItemRespDTO> selectPublishedPage(Page<RecipeItemRespDTO> page,
            @Param("status") Integer status,
            @Param("categoryId") Long categoryId,
            @Param("difficultyId") Long difficultyId,
            @Param("keyword") String keyword);

    /**
     * 分页查询某身份的菜谱(我的菜谱):状态可选过滤,更新时间倒序;
     * limit/offset 与 total 由分页插件按首参 Page 拦截回填
     * @return 当前页列表摘要(tags 为 null,由 service 组装;total 已由分页插件回填)
     */
    Page<RecipeItemRespDTO> selectMyPage(Page<RecipeItemRespDTO> page,
            @Param("identityId") long identityId,
            @Param("status") Integer status);
}
