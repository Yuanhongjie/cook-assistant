package com.assistant.cook.controller.recipe;

import com.assistant.cook.common.auth.UserContext;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.common.dto.PageReqDTO;
import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.dto.recipe.RecipeDetailRespDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.dto.recipe.RecipeStateRespDTO;
import com.assistant.cook.service.RecipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 菜谱接口:HTTP 一律 200,错误语义由返回体 code 表达。
 *
 * <p>均需登录;草稿仅作者可见,已发布全员可读。
 * 保存为整体覆盖语义,状态推进只经 publish 方法。
 * 操作人 id 在本层从 UserContext 取得后透传 service,service 不读登录态。</p>
 */
@RestController
@Tag(name = "菜谱", description = "均需登录;HTTP 恒 200,错误语义由返回体 code 表达")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    /**
     * @description 创建菜谱草稿:状态固定草稿,不触发发布校验
     * @return data=新菜谱 id
     */
    @Operation(summary = "创建菜谱草稿", description = "状态固定草稿,不触发发布校验;内容校验失败 20002,明细超限 20006")
    @PostMapping("/recipe")
    public ApiResponse<Long> create(@RequestBody @Valid RecipeSaveReqDTO req) {
        return ApiResponse.ok(recipeService.create(req, UserContext.requireUserId()));
    }

    /**
     * @description 整体覆盖保存菜谱:主表内容字段 + 四组明细全删全插;不改状态与发布时间
     */
    @Operation(summary = "保存菜谱", description = "整体覆盖,已发布保存即时生效;菜谱不存在 20000,非作者 20001,内容校验失败 20002,明细超限 20006")
    @PutMapping("/recipe/{recipeId}")
    public ApiResponse<RecipeStateRespDTO> save(@PathVariable Long recipeId,
                                                @RequestBody @Valid RecipeSaveReqDTO req) {
        return ApiResponse.ok(recipeService.save(recipeId, req, UserContext.requireUserId()));
    }

    /**
     * @description 发布菜谱:草稿 → 已发布,单向不可逆;需满足标题 + 原料≥1 + 步骤≥1
     */
    @Operation(summary = "发布菜谱", description = "菜谱不存在 20000,非作者 20001,重复发布 20003,标题/原料/步骤条件不满足 20004")
    @PostMapping("/recipe/{recipeId}/publish")
    public ApiResponse<RecipeStateRespDTO> publish(@PathVariable Long recipeId) {
        return ApiResponse.ok(recipeService.publish(recipeId, UserContext.requireUserId()));
    }

    /**
     * @description 菜谱详情:主表 + 原料/工具/步骤/标签;草稿仅作者可读
     */
    @Operation(summary = "菜谱详情", description = "菜谱不存在 20000,草稿非作者读取 20001;图片字段返回访问 URL")
    @GetMapping("/recipe/{recipeId}")
    public ApiResponse<RecipeDetailRespDTO> detail(@PathVariable Long recipeId) {
        return ApiResponse.ok(recipeService.detail(recipeId, UserContext.requireUserId()));
    }

    /**
     * @description 已发布菜谱分页:分类/难度精确过滤,keyword 标题模糊,发布时间倒序
     */
    @Operation(summary = "已发布菜谱分页", description = "需登录;后续如开放游客浏览再入白名单")
    @PostMapping("/recipe/page")
    public ApiResponse<PageRespDTO<RecipeItemRespDTO>> page(RecipePageReqDTO query) {
        return ApiResponse.ok(recipeService.pagePublished(query));
    }

    /**
     * @description 我的菜谱分页:仅当前用户的菜谱,可按状态过滤,更新时间倒序
     */
    @Operation(summary = "我的菜谱分页")
    @GetMapping("/recipe/my")
    public ApiResponse<PageRespDTO<RecipeItemRespDTO>> my(
            @RequestParam(required = false) Integer status,
            PageReqDTO page) {
        return ApiResponse.ok(recipeService.my(status, page, UserContext.requireUserId()));
    }

    /**
     * @description 删除菜谱:逻辑删,连带四组明细;仅作者可操作
     */
    @Operation(summary = "删除菜谱", description = "逻辑删除,连带四组明细;菜谱不存在 20000,非作者 20001")
    @DeleteMapping("/recipe/{recipeId}")
    public ApiResponse<Void> delete(@PathVariable Long recipeId) {
        recipeService.delete(recipeId, UserContext.requireUserId());
        return ApiResponse.ok(null);
    }
}
