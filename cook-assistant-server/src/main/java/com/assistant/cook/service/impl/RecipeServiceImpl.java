package com.assistant.cook.service.impl;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.common.dto.PageReqDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.dto.recipe.RecipeDetailRespDTO;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.dto.recipe.RecipeStateRespDTO;
import com.assistant.cook.entity.RecipeDO;
import com.assistant.cook.entity.RecipeIngredientDO;
import com.assistant.cook.entity.RecipeStepDO;
import com.assistant.cook.entity.RecipeToolDO;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.enums.RecipeStatusEnums;
import com.assistant.cook.errorcode.RecipeErrorCode;
import com.assistant.cook.mapper.RecipeMapper;
import com.assistant.cook.service.FileService;
import com.assistant.cook.service.RecipeIngredientService;
import com.assistant.cook.service.RecipeStepService;
import com.assistant.cook.service.RecipeTagService;
import com.assistant.cook.service.RecipeToolService;
import com.assistant.cook.service.RecipeService;
import com.assistant.cook.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 菜谱服务实现。
 *
 * <p>实现要点:保存为整体覆盖语义——主表更新 + 四组明细在同一事务内全删全插
 * (逻辑删除走 @TableLogic,mapper.delete 实际为置 is_deleted=1 的 UPDATE);
 * 状态与发布时间不由保存接口触碰,只有 publish 方法推进状态机;
 * 图片不存 URL,详情与列表响应期经 FileService 批量解析访问地址。</p>
 */
@Service
public class RecipeServiceImpl extends BaseService<RecipeMapper, RecipeDO> implements RecipeService {

    /** 单菜谱明细条数上限(防异常 payload,取值见菜谱模块设计) */
    private static final int MAX_INGREDIENTS = 50;
    private static final int MAX_TOOLS = 20;
    private static final int MAX_STEPS = 30;
    private static final int MAX_TAGS = 10;

    private final RecipeIngredientService ingredientService;

    private final RecipeToolService toolService;

    private final RecipeStepService stepService;

    private final RecipeTagService tagService;

    private final FileService fileService;

    private final UserService userService;

    public RecipeServiceImpl(RecipeIngredientService ingredientService, RecipeToolService toolService,
                             RecipeStepService stepService, RecipeTagService tagService,
                             FileService fileService, UserService userService) {
        this.ingredientService = ingredientService;
        this.toolService = toolService;
        this.stepService = stepService;
        this.tagService = tagService;
        this.fileService = fileService;
        this.userService = userService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RecipeSaveReqDTO req, long userId) {
        validateContent(req);

        RecipeDO recipe = new RecipeDO();
        applyContent(recipe, req);
        recipe.setStatus(RecipeStatusEnums.DRAFT.getValue());
        recipe.setCreateBy(userId);
        recipe.setUpdateBy(userId);
        mapper.insert(recipe);

        ingredientService.replaceForRecipe(recipe.getId(), req.ingredients(), userId);
        toolService.replaceForRecipe(recipe.getId(), req.tools(), userId);
        stepService.replaceForRecipe(recipe.getId(), req.steps(), userId);
        tagService.replaceForRecipe(recipe.getId(), req.tagIds(), userId);
        return recipe.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecipeStateRespDTO save(Long recipeId, RecipeSaveReqDTO req, long userId) {
        validateContent(req);
        RecipeDO recipe = requireOwned(recipeId, userId);

        // 只更新内容字段:状态与发布时间归 publish 方法管,保存不触碰状态机
        applyContent(recipe, req);
        recipe.setUpdateBy(userId);
        mapper.updateById(recipe);

        ingredientService.replaceForRecipe(recipeId, req.ingredients(), userId);
        toolService.replaceForRecipe(recipeId, req.tools(), userId);
        stepService.replaceForRecipe(recipeId, req.steps(), userId);
        tagService.replaceForRecipe(recipeId, req.tagIds(), userId);
        return new RecipeStateRespDTO(recipeId, recipe.getStatus(), recipe.getPublishTime());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecipeStateRespDTO publish(Long recipeId, long userId) {
        RecipeDO recipe = requireOwned(recipeId, userId);
        if (RecipeStatusEnums.fromValue(recipe.getStatus()) == RecipeStatusEnums.PUBLISHED) {
            throw new BusinessException(RecipeErrorCode.RECIPE_ALREADY_PUBLISHED);
        }
        if (isBlank(recipe.getTitle())
                || ingredientService.countByRecipe(recipeId) < 1
                || stepService.countByRecipe(recipeId) < 1) {
            throw new BusinessException(RecipeErrorCode.RECIPE_PUBLISH_CONDITION_NOT_MET);
        }

        recipe.setStatus(RecipeStatusEnums.PUBLISHED.getValue());
        recipe.setUpdateBy(userId);
        if (recipe.getPublishTime() == null) {
            // 发布时间只在首次发布写入,后续编辑不刷新
            recipe.setPublishTime(java.time.LocalDateTime.now());
        }
        mapper.updateById(recipe);
        return new RecipeStateRespDTO(recipeId, recipe.getStatus(), recipe.getPublishTime());
    }

    @Override
    public RecipeDetailRespDTO detail(Long recipeId, long userId) {
        RecipeDO recipe = requireById(recipeId, RecipeErrorCode.RECIPE_NOT_FOUND);
        boolean isAuthor = recipe.getCreateBy() != null
                && recipe.getCreateBy() == userId;
        if (!isAuthor
                && RecipeStatusEnums.fromValue(recipe.getStatus()) != RecipeStatusEnums.PUBLISHED) {
            // 草稿仅作者可见;已发布全员可读
            throw new BusinessException(RecipeErrorCode.RECIPE_ACCESS_DENIED);
        }

        List<RecipeIngredientDO> ingredients = ingredientService.listByRecipe(recipeId);
        List<RecipeToolDO> tools = toolService.listByRecipe(recipeId);
        List<RecipeStepDO> steps = stepService.listByRecipe(recipeId);
        List<Long> tagIds = tagService.listDictDataIds(recipeId);

        List<Long> fileIds = new java.util.ArrayList<>();
        if (recipe.getCoverFileId() != null) {
            fileIds.add(recipe.getCoverFileId());
        }
        steps.stream().filter(s -> s.getImageFileId() != null).forEach(s -> fileIds.add(s.getImageFileId()));
        Map<Long, String> urls = fileService.publicUrls(fileIds);

        String nickname = nicknameOf(recipe.getCreateBy());
        return new RecipeDetailRespDTO(
                recipe.getId(), recipe.getTitle(),
                recipe.getCoverFileId() == null ? null : urls.get(recipe.getCoverFileId()), recipe.getSummary(),
                recipe.getDefaultServing(), recipe.getTotalMinutes(), recipe.getDifficultyId(),
                recipe.getCategoryId(), tagIds, recipe.getTips(), recipe.getStatus(), recipe.getPublishTime(),
                nickname,
                ingredients.stream().map(i -> new RecipeDetailRespDTO.IngredientView(
                        i.getName(), i.getAmount(), i.getUnitId(), i.getTypeId())).toList(),
                tools.stream().map(t -> new RecipeDetailRespDTO.ToolView(t.getToolName())).toList(),
                steps.stream().map(s -> new RecipeDetailRespDTO.StepView(
                        s.getStepNo(), s.getDescription(),
                        s.getImageFileId() == null ? null : urls.get(s.getImageFileId()),
                        s.getMinutes(), s.getToolName())).toList());
    }

    @Override
    public PageRespDTO<RecipeItemRespDTO> pagePublished(RecipePageReqDTO query) {
        PageReqDTO page = query.page();
        Page<RecipeDO> p = new Page<>(page.pageNum(), page.pageSize());
        LambdaQueryWrapper<RecipeDO> wrapper = new LambdaQueryWrapper<RecipeDO>()
                .eq(RecipeDO::getStatus, RecipeStatusEnums.PUBLISHED.getValue())
                .eq(query.categoryId() != null, RecipeDO::getCategoryId, query.categoryId())
                .eq(query.difficultyId() != null, RecipeDO::getDifficultyId, query.difficultyId())
                .like(notBlank(query.keyword()), RecipeDO::getTitle, query.keyword())
                .orderByDesc(RecipeDO::getPublishTime);
        return toItemPage(mapper.selectPage(p, wrapper));
    }

    @Override
    public PageRespDTO<RecipeItemRespDTO> my(Integer status, PageReqDTO page, long userId) {
        Page<RecipeDO> p = new Page<>(page.pageNum(), page.pageSize());
        LambdaQueryWrapper<RecipeDO> wrapper = new LambdaQueryWrapper<RecipeDO>()
                .eq(RecipeDO::getCreateBy, userId)
                .eq(status != null, RecipeDO::getStatus, status)
                .orderByDesc(RecipeDO::getUpdateTime);
        return toItemPage(mapper.selectPage(p, wrapper));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long recipeId, long userId) {
        requireOwned(recipeId, userId);
        mapper.deleteById(recipeId);
        ingredientService.deleteByRecipe(recipeId);
        toolService.deleteByRecipe(recipeId);
        stepService.deleteByRecipe(recipeId);
        tagService.deleteByRecipe(recipeId);
    }

    // ---------- 私有实现 ----------

    /** 校验内容合法性:标题必填、明细条数与必填字段,违规统一 20002/20006 */
    private void validateContent(RecipeSaveReqDTO req) {
        if (isBlank(req.title())) {
            throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "标题不能为空");
        }
        List<RecipeSaveReqDTO.IngredientItem> ingredients = orEmpty(req.ingredients());
        List<RecipeSaveReqDTO.ToolItem> tools = orEmpty(req.tools());
        List<RecipeSaveReqDTO.StepItem> steps = orEmpty(req.steps());
        List<Long> tagIds = orEmpty(req.tagIds());
        if (ingredients.size() > MAX_INGREDIENTS || tools.size() > MAX_TOOLS
                || steps.size() > MAX_STEPS || tagIds.size() > MAX_TAGS) {
            throw new BusinessException(RecipeErrorCode.RECIPE_DETAIL_LIMIT_EXCEEDED);
        }
        for (RecipeSaveReqDTO.IngredientItem item : ingredients) {
            if (isBlank(item.name())) {
                throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "原料名称不能为空");
            }
        }
        for (RecipeSaveReqDTO.ToolItem item : tools) {
            if (isBlank(item.toolName())) {
                throw new BusinessException(RecipeErrorCode.RECIPE_PARAM_INVALID, "工具名称不能为空");
            }
        }
        for (RecipeSaveReqDTO.StepItem item : steps) {
            if (isBlank(item.description())) {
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
    private RecipeDO requireOwned(Long recipeId, long userId) {
        RecipeDO recipe = requireById(recipeId, RecipeErrorCode.RECIPE_NOT_FOUND);
        if (recipe.getCreateBy() == null || recipe.getCreateBy() != userId) {
            throw new BusinessException(RecipeErrorCode.RECIPE_ACCESS_DENIED);
        }
        return recipe;
    }

    /** 分页 DO 转列表摘要:批量解析封面 URL、标签与作者昵称,避免逐行查询 */
    private PageRespDTO<RecipeItemRespDTO> toItemPage(Page<RecipeDO> page) {
        List<RecipeDO> records = page.getRecords();
        Map<Long, String> coverUrls = fileService.publicUrls(records.stream()
                .map(RecipeDO::getCoverFileId)
                .filter(java.util.Objects::nonNull)
                .toList());
        Map<Long, List<Long>> tagsByRecipe = tagService.listDictDataIdsByRecipeIds(records.stream().map(RecipeDO::getId).toList());
        Map<Long, String> nicknames = nicknames(records.stream().map(RecipeDO::getCreateBy).toList());

        List<RecipeItemRespDTO> items = records.stream().map(r -> new RecipeItemRespDTO(
                r.getId(), r.getTitle(), r.getCoverFileId() == null ? null : coverUrls.get(r.getCoverFileId()),
                r.getSummary(),
                r.getDefaultServing(), r.getTotalMinutes(), r.getDifficultyId(), r.getCategoryId(),
                tagsByRecipe.getOrDefault(r.getId(), List.of()), r.getStatus(), r.getPublishTime(),
                nicknames.get(r.getCreateBy()))).toList();
        return new PageRespDTO<>(items, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 批量解析作者昵称;作者已删除时映射值为 null */
    private Map<Long, String> nicknames(Collection<Long> userIds) {
        List<Long> distinct = userIds.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (distinct.isEmpty()) {
            return Map.of();
        }
        return userService.findByIds(distinct).stream()
                .collect(Collectors.toMap(UserDO::getId, UserDO::getNickname, (a, b) -> a));
    }

    private String nicknameOf(Long userId) {
        if (userId == null) {
            return null;
        }
        UserDO user = userService.findById(userId);
        return user == null ? null : user.getNickname();
    }



    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean notBlank(String value) {
        return !isBlank(value);
    }

    private <T> List<T> orEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }
}
