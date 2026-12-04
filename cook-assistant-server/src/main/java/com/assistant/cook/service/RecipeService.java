package com.assistant.cook.service;

import com.assistant.cook.common.dto.PageReqDTO;
import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.dto.recipe.RecipeDetailRespDTO;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.dto.recipe.RecipeStateRespDTO;

/**
 * 菜谱服务:菜谱的创建/保存/发布/详情/列表/删除。
 *
 * <p>状态契约:仅草稿(1)与已发布(2)两态;发布单向不可逆,重复发布报 20003;
 * 已发布菜谱编辑保存即时生效,不回退草稿。草稿仅作者可见,已发布全员可见。
 * 保存为整体覆盖语义:主表更新 + 四组明细全删全插,同一事务内完成。</p>
 *
 * <p>操作人约定:当前用户 id 由 Controller 层从 UserContext 取得后作为参数透传,
 * 本接口及其实现不读取登录态。</p>
 */
public interface RecipeService {

    /**
     * @description 创建菜谱草稿,创建即落库为 DRAFT
     * @param identityId 操作人(作者)id
     * @return 菜谱 id
     * @throws BusinessException 内容校验失败(20002)或明细超限(20006)
     */
    Long create(RecipeSaveReqDTO req, long identityId);

    /**
     * @description 保存菜谱(整体覆盖):草稿保存仍为草稿,已发布保存即时生效
     * @param identityId 操作人 id
     * @return 菜谱 id 与保存后的状态
     * @throws BusinessException 菜谱不存在(20000)、非作者(20001)、内容校验失败(20002)或明细超限(20006)
     */
    RecipeStateRespDTO save(Long recipeId, RecipeSaveReqDTO req, long identityId);

    /**
     * @description 发布菜谱(仅作者,单向):校验标题、原料 ≥1、步骤 ≥1,首次发布写发布时间
     * @param identityId 操作人 id
     * @return 菜谱 id、发布后状态与发布时间
     * @throws BusinessException 菜谱不存在(20000)、非作者(20001)、重复发布(20003)或条件不满足(20004)
     */
    RecipeStateRespDTO publish(Long recipeId, long identityId);

    /**
     * @description 查询菜谱详情:草稿仅作者可读,已发布全员可读;明细按序号升序
     * @param identityId 当前用户 id(判定草稿可见性)
     * @return 详情全量数据,图片字段为解析后的访问 URL(可空)
     * @throws BusinessException 菜谱不存在(20000)或草稿非作者读取(20001)
     */
    RecipeDetailRespDTO detail(Long recipeId, long identityId);

    /**
     * @description 已发布菜谱分页,按发布时间倒序,全员可见
     * @param query 筛选条件 + 分页参数
     * @return 分页摘要列表,不含明细
     */
    PageRespDTO<RecipeItemRespDTO> pagePublished(RecipePageReqDTO query);

    /**
     * @description 我的菜谱分页(含草稿与已发布),按更新时间倒序;status 可空表示全部
     * @param identityId 当前用户 id
     * @param page 分页参数(缺省与边界由 PageReqDTO 收敛)
     * @return 分页摘要列表,不含明细
     */
    PageRespDTO<RecipeItemRespDTO> my(Integer status, PageReqDTO page, long identityId);

    /**
     * @description 删除菜谱(仅作者,逻辑删,连带四组明细)
     * @param identityId 操作人 id
     * @throws BusinessException 菜谱不存在(20000)或非作者(20001)
     */
    void delete(Long recipeId, long identityId);
}
