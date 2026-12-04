package com.assistant.cook.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.common.dto.PageReqDTO;
import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.dto.recipe.IngredientItemDTO;
import com.assistant.cook.dto.recipe.IngredientViewDTO;
import com.assistant.cook.dto.recipe.RecipeDetailRespDTO;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.dto.recipe.RecipeStateRespDTO;
import com.assistant.cook.dto.recipe.StepItemDTO;
import com.assistant.cook.dto.recipe.StepViewDTO;
import com.assistant.cook.dto.recipe.ToolItemDTO;
import com.assistant.cook.dto.recipe.ToolViewDTO;
import com.assistant.cook.entity.RecipeDO;
import com.assistant.cook.enums.RecipeStatusEnums;
import com.assistant.cook.errorcode.RecipeErrorCode;
import com.assistant.cook.mapper.RecipeMapper;
import com.assistant.cook.service.RecipeIngredientService;
import com.assistant.cook.service.RecipeStepService;
import com.assistant.cook.service.RecipeTagService;
import com.assistant.cook.service.RecipeToolService;
import com.assistant.cook.service.RecipeService;
import com.assistant.cook.service.UserIdentityService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 菜谱服务实现。
 *
 * <p>实现要点:保存为整体覆盖语义——主表更新 + 四组明细在同一事务内全删全插
 * (逻辑删除走 @TableLogic,baseMapper.delete 实际为置 is_deleted=1 的 UPDATE);
 * 状态与发布时间不由保存接口触碰,只有 publish 方法推进状态机;
 * 图片不存 URL,出参返回文件 id,由前端图片组件加载。</p>
 */
@Service
public class RecipeServiceImpl extends BaseServiceImpl<RecipeMapper, RecipeDO> implements RecipeService {

    /** 单菜谱明细条数上限(防异常 payload,取值见菜谱模块设计) */
    private static final int MAX_INGREDIENTS = 50;
    private static final int MAX_TOOLS = 20;
    private static final int MAX_STEPS = 30;
    private static final int MAX_TAGS = 10;

    private final RecipeIngredientService ingredientService;

    private final RecipeToolService toolService;

    private final RecipeStepService stepService;

    private final RecipeTagService tagService;

    private final UserIdentityService userIdentityService;

    public RecipeServiceImpl(RecipeIngredientService ingredientService, RecipeToolService toolService,
                             RecipeStepService stepService, RecipeTagService tagService,
                             UserIdentityService userIdentityService) {
        this.ingredientService = ingredientService;
        this.toolService = toolService;
        this.stepService = stepService;
        this.tagService = tagService;
        this.userIdentityService = userIdentityService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RecipeSaveReqDTO req, long identityId) {
        validateContent(req);

        RecipeDO recipe = new RecipeDO();
        applyContent(recipe, req);
        recipe.setStatus(RecipeStatusEnums.DRAFT.getValue());
        recipe.setCreateBy(identityId);
        recipe.setUpdateBy(identityId);
        baseMapper.insert(recipe);

        ingredientService.replaceForRecipe(recipe.getId(), req.ingredients(), identityId);
        toolService.replaceForRecipe(recipe.getId(), req.tools(), identityId);
        stepService.replaceForRecipe(recipe.getId(), req.steps(), identityId);
        tagService.replaceForRecipe(recipe.getId(), req.tagIds(), identityId);
        return recipe.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecipeStateRespDTO save(Long recipeId, RecipeSaveReqDTO req, long identityId) {
        validateContent(req);
        RecipeDO recipe = requireOwned(recipeId, identityId);

        // 只更新内容字段:状态与发布时间归 publish 方法管,保存不触碰状态机
        applyContent(recipe, req);
        recipe.setUpdateBy(identityId);
        baseMapper.updateById(recipe);

        ingredientService.replaceForRecipe(recipeId, req.ingredients(), identityId);
        toolService.replaceForRecipe(recipeId, req.tools(), identityId);
        stepService.replaceForRecipe(recipeId, req.steps(), identityId);
        tagService.replaceForRecipe(recipeId, req.tagIds(), identityId);
        return new RecipeStateRespDTO(recipeId, recipe.getStatus(), recipe.getPublishTime());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecipeStateRespDTO publish(Long recipeId, long identityId) {
        RecipeDO recipe = requireOwned(recipeId, identityId);
        if (RecipeStatusEnums.fromValue(recipe.getStatus()) == RecipeStatusEnums.PUBLISHED) {
            throw new BusinessException(RecipeErrorCode.RECIPE_ALREADY_PUBLISHED);
        }
        if (StrUtil.isBlank(recipe.getTitle())
                || ingredientService.countByRecipe(recipeId) < 1
                || stepService.countByRecipe(recipeId) < 1) {
            throw new BusinessException(RecipeErrorCode.RECIPE_PUBLISH_CONDITION_NOT_MET);
        }

        recipe.setStatus(RecipeStatusEnums.PUBLISHED.getValue());
        recipe.setUpdateBy(identityId);
        if (recipe.getPublishTime() == null) {
            // 发布时间只在首次发布写入,后续编辑不刷新
            recipe.setPublishTime(java.time.LocalDateTime.now());
        }
        baseMapper.updateById(recipe);
        return new RecipeStateRespDTO(recipeId, recipe.getStatus(), recipe.getPublishTime());
    }

    @Override
    public RecipeDetailRespDTO detail(Long recipeId, long identityId) {
        RecipeDO recipe = requireById(recipeId, RecipeErrorCode.RECIPE_NOT_FOUND);
        boolean isAuthor = recipe.getCreateBy() != null
                && recipe.getCreateBy() == identityId;
        if (!isAuthor
                && RecipeStatusEnums.fromValue(recipe.getStatus()) != RecipeStatusEnums.PUBLISHED) {
            // 草稿仅作者可见;已发布全员可读
            throw new BusinessException(RecipeErrorCode.RECIPE_ACCESS_DENIED);
        }

        // 明细域出参即详情视图,编排层只聚合不再做 DO 映射
        List<IngredientViewDTO> ingredients = ingredientService.listByRecipe(recipeId);
        List<ToolViewDTO> tools = toolService.listByRecipe(recipeId);
        List<StepViewDTO> steps = stepService.listByRecipe(recipeId);
        List<Long> tagIds = tagService.listDictDataIds(recipeId);

        String nickname = userIdentityService.nicknameByIdentityId(recipe.getCreateBy());
        return new RecipeDetailRespDTO(
                recipe.getId(), recipe.getTitle(),
                recipe.getCoverFileId(), recipe.getSummary(),
                recipe.getDefaultServing(), recipe.getTotalMinutes(), recipe.getDifficultyId(),
                recipe.getCategoryId(), tagIds, recipe.getTips(), recipe.getStatus(), recipe.getPublishTime(),
                nickname, ingredients, tools, steps);
    }

    @Override
    public PageRespDTO<RecipeItemRespDTO> pagePublished(RecipePageReqDTO query) {
        PageReqDTO page = query.page();
        Page<RecipeItemRespDTO> p = new Page<>(page.pageNum(), page.pageSize());
        // 查询落 XML(RecipeMapper.selectPublishedPage)直出列表摘要 DTO,标签由标签域批量组装;后续多表扩展(标签过滤等)在此生长
        Page<RecipeItemRespDTO> result = baseMapper.selectPublishedPage(p,
                RecipeStatusEnums.PUBLISHED.getValue(),
                query.categoryId(), query.difficultyId(), query.keyword());
        result.setRecords(tagService.attachTags(result.getRecords()));
        return toPageResponse(result);
    }

    @Override
    public PageRespDTO<RecipeItemRespDTO> my(Integer status, PageReqDTO page, long identityId) {
        Page<RecipeItemRespDTO> p = new Page<>(page.pageNum(), page.pageSize());
        // 列表分页统一直出 DTO(RecipeMapper.selectMyPage),标签由标签域批量组装;筛选扩展在此生长
        Page<RecipeItemRespDTO> result = baseMapper.selectMyPage(p, identityId, status);
        result.setRecords(tagService.attachTags(result.getRecords()));
        return toPageResponse(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long recipeId, long identityId) {
        requireOwned(recipeId, identityId);
        baseMapper.deleteById(recipeId);
        ingredientService.deleteByRecipe(recipeId);
        toolService.deleteByRecipe(recipeId);
        stepService.deleteByRecipe(recipeId);
        tagService.deleteByRecipe(recipeId);
    }

    // ---------- 私有实现 ----------

    /** 校验内容合法性:标题必填、明细条数与必填字段,违规统一 20002/20006 */
    private void validateContent(RecipeSaveReqDTO req) {
        if (StrUtil.isBlank(req.title())) {
            throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "标题不能为空");
        }
        List<IngredientItemDTO> ingredients = CollUtil.emptyIfNull(req.ingredients());
        List<ToolItemDTO> tools = CollUtil.emptyIfNull(req.tools());
        List<StepItemDTO> steps = CollUtil.emptyIfNull(req.steps());
        List<Long> tagIds = CollUtil.emptyIfNull(req.tagIds());
        if (ingredients.size() > MAX_INGREDIENTS || tools.size() > MAX_TOOLS
                || steps.size() > MAX_STEPS || tagIds.size() > MAX_TAGS) {
            throw new BusinessException(RecipeErrorCode.RECIPE_DETAIL_LIMIT_EXCEEDED);
        }
        for (IngredientItemDTO item : ingredients) {
            if (StrUtil.isBlank(item.name())) {
                throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "原料名称不能为空");
            }
        }
        for (ToolItemDTO item : tools) {
            if (StrUtil.isBlank(item.toolName())) {
                throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "工具名称不能为空");
            }
        }
        for (StepItemDTO item : steps) {
            if (StrUtil.isBlank(item.description())) {
                throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "步骤描述不能为空");
            }
        }
    }

    /** 把请求中的内容字段装填到 DO(不含状态、发布时间与操作人字段) */
    private void applyContent(RecipeDO recipe, RecipeSaveReqDTO req) {
        recipe.setTitle(req.title());
        recipe.setSummary(req.summary());
        recipe.setCoverFileId(req.coverFileId());
        recipe.setDefaultServing(req.defaultServing());
        recipe.setTotalMinutes(req.totalMinutes());
        recipe.setDifficultyId(req.difficultyId());
        recipe.setCategoryId(req.categoryId());
        recipe.setTips(req.tips());
    }

    /** 属主校验:不存在抛 20000,非作者抛 20001 */
    private RecipeDO requireOwned(Long recipeId, long identityId) {
        RecipeDO recipe = requireById(recipeId, RecipeErrorCode.RECIPE_NOT_FOUND);
        if (recipe.getCreateBy() == null || recipe.getCreateBy() != identityId) {
            throw new BusinessException(RecipeErrorCode.RECIPE_ACCESS_DENIED);
        }
        return recipe;
    }
}
