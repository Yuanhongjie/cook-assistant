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

@RestController
@Tag(name = "菜谱", description = "菜谱保存、发布、查询与删除,均需登录(page 除外)")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @Operation(summary = "创建菜谱草稿", description = "状态固定草稿,不触发发布校验;data=新菜谱 id")
    @PostMapping("/recipe")
    public ApiResponse<Long> create(@RequestBody @Valid RecipeSaveReqDTO req) {
        return ApiResponse.ok(recipeService.create(req, UserContext.requireActiveIdentityId()));
    }

    @Operation(summary = "保存菜谱", description = "整体覆盖,已发布保存即时生效,不改状态与发布时间")
    @PutMapping("/recipe/{recipeId}")
    public ApiResponse<RecipeStateRespDTO> save(@PathVariable Long recipeId,
                                                @RequestBody @Valid RecipeSaveReqDTO req) {
        return ApiResponse.ok(recipeService.save(recipeId, req, UserContext.requireActiveIdentityId()));
    }

    @Operation(summary = "发布菜谱", description = "草稿→已发布,单向不可逆;需满足标题+原料≥1+步骤≥1")
    @PostMapping("/recipe/{recipeId}/publish")
    public ApiResponse<RecipeStateRespDTO> publish(@PathVariable Long recipeId) {
        return ApiResponse.ok(recipeService.publish(recipeId, UserContext.requireActiveIdentityId()));
    }

    @Operation(summary = "菜谱详情", description = "主表+原料/工具/步骤/标签;草稿仅作者可读;图片字段返回访问 URL")
    @GetMapping("/recipe/{recipeId}")
    public ApiResponse<RecipeDetailRespDTO> detail(@PathVariable Long recipeId) {
        return ApiResponse.ok(recipeService.detail(recipeId, UserContext.requireActiveIdentityId()));
    }

    @Operation(summary = "已发布菜谱分页", description = "公开接口,无需登录,已发布内容对游客开放浏览;分类/难度精确过滤,keyword 标题模糊,发布时间倒序")
    @PostMapping("/recipe/page")
    public ApiResponse<PageRespDTO<RecipeItemRespDTO>> page(RecipePageReqDTO query) {
        return ApiResponse.ok(recipeService.pagePublished(query));
    }

    @Operation(summary = "我的菜谱分页", description = "仅当前用户的菜谱,可按 status 过滤,更新时间倒序")
    @GetMapping("/recipe/my")
    public ApiResponse<PageRespDTO<RecipeItemRespDTO>> my(
            @RequestParam(required = false) Integer status,
            PageReqDTO page) {
        return ApiResponse.ok(recipeService.my(status, page, UserContext.requireActiveIdentityId()));
    }

    @Operation(summary = "删除菜谱", description = "逻辑删除,连带四组明细,仅作者可操作")
    @DeleteMapping("/recipe/{recipeId}")
    public ApiResponse<Void> delete(@PathVariable Long recipeId) {
        recipeService.delete(recipeId, UserContext.requireActiveIdentityId());
        return ApiResponse.ok(null);
    }
}
