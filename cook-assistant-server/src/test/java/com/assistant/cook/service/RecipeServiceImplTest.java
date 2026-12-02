package com.assistant.cook.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.dto.PageReqDTO;
import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.dto.recipe.RecipeDetailRespDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.dto.recipe.RecipeStateRespDTO;
import com.assistant.cook.entity.FileMetaDO;
import com.assistant.cook.entity.RecipeDO;
import com.assistant.cook.entity.RecipeIngredientDO;
import com.assistant.cook.entity.RecipeStepDO;
import com.assistant.cook.entity.RecipeToolDO;
import com.assistant.cook.mapper.FileMetaMapper;
import com.assistant.cook.mapper.RecipeIngredientMapper;
import com.assistant.cook.mapper.RecipeMapper;
import com.assistant.cook.mapper.RecipeStepMapper;
import com.assistant.cook.mapper.RecipeTagMapper;
import com.assistant.cook.mapper.RecipeToolMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 菜谱服务集成测试(H2 内存库):覆盖状态机、属主校验、整体覆盖保存与逻辑删除语义。
 */
@SpringBootTest
class RecipeServiceImplTest {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RecipeMapper recipeMapper;

    @Autowired
    private RecipeIngredientMapper ingredientMapper;

    @Autowired
    private RecipeToolMapper toolMapper;

    @Autowired
    private RecipeStepMapper stepMapper;

    @Autowired
    private RecipeTagMapper tagMapper;

    @Autowired
    private FileMetaMapper fileMetaMapper;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        // 共享 H2 内存库,先清业务表保证用例隔离(mapper.delete 是逻辑删,需物理清)
        jdbcTemplate.update("DELETE FROM recipe");
        jdbcTemplate.update("DELETE FROM recipe_ingredient");
        jdbcTemplate.update("DELETE FROM recipe_tool");
        jdbcTemplate.update("DELETE FROM recipe_step");
        jdbcTemplate.update("DELETE FROM recipe_tag");
        jdbcTemplate.update("DELETE FROM file_meta");
    }

    /** 构建一份可通过发布校验的完整请求:一条原料 + 一个步骤 */
    private RecipeSaveReqDTO fullReq() {
        return new RecipeSaveReqDTO("酸辣土豆丝", "家常快手菜", null, 2, 15, 5L, 1L,
                List.of(11L, 12L), "趁热吃",
                List.of(new RecipeSaveReqDTO.IngredientItem("土豆", "2个", 3L, 1L)),
                List.of(new RecipeSaveReqDTO.ToolItem("炒锅")),
                List.of(new RecipeSaveReqDTO.StepItem("切丝泡水", null, 5, null)));
    }

    /** 构建无明细的最小请求(仅标题) */
    private RecipeSaveReqDTO bareReq() {
        return new RecipeSaveReqDTO("空白草稿", null, null, null, null, null, null, null, null,
                null, null, null);
    }

    private RecipeDO loadRecipe(Long recipeId) {
        return recipeMapper.selectById(recipeId);
    }

    private List<RecipeIngredientDO> activeIngredients(Long recipeId) {
        return ingredientMapper.selectList(new LambdaQueryWrapper<RecipeIngredientDO>()
                .eq(RecipeIngredientDO::getRecipeId, recipeId));
    }

    @Nested
    class Create {

        @Test
        void createPersistsDraftWithAuthorAndDetails() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            RecipeDO recipe = loadRecipe(recipeId);
            assertNotNull(recipe);
            assertEquals(1, recipe.getStatus());
            assertEquals(1L, recipe.getCreateBy());
            assertNull(recipe.getPublishTime());
            assertEquals("酸辣土豆丝", recipe.getTitle());
            assertEquals(1, activeIngredients(recipeId).size());
            assertEquals(1, activeIngredients(recipeId).get(0).getSortNo());
            assertEquals(1, stepMapper.selectCount(new LambdaQueryWrapper<RecipeStepDO>()
                    .eq(RecipeStepDO::getRecipeId, recipeId)));
            assertEquals(2, tagMapper.selectCount(new LambdaQueryWrapper<com.assistant.cook.entity.RecipeTagDO>()
                    .eq(com.assistant.cook.entity.RecipeTagDO::getRecipeId, recipeId)));
        }
    }

    @Nested
    class Save {

        @Test
        void saveByNonAuthorDenied() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.save(recipeId, fullReq(), 2L));
            assertEquals(20001, e.getCode());
        }

        @Test
        void saveOverwritesDetailsFully() {
            Long recipeId = recipeService.create(fullReq(), 1L);
            RecipeSaveReqDTO updated = new RecipeSaveReqDTO("酸辣土豆丝", null, null, null, null, null, null,
                    null, null,
                    List.of(new RecipeSaveReqDTO.IngredientItem("土豆", "1个", 3L, 1L),
                            new RecipeSaveReqDTO.IngredientItem("青椒", "1个", 3L, 2L)),
                    List.of(),
                    List.of());

            RecipeStateRespDTO result = recipeService.save(recipeId, updated, 1L);

            assertEquals(1, result.status());
            assertEquals(2, activeIngredients(recipeId).size());
            assertEquals(0, toolMapper.selectCount(new LambdaQueryWrapper<RecipeToolDO>()
                    .eq(RecipeToolDO::getRecipeId, recipeId)));
        }

        @Test
        void saveMissingRecipeReturns20000() {
            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.save(99999L, fullReq(), 1L));
            assertEquals(20000, e.getCode());
        }
    }

    @Nested
    class Publish {

        @Test
        void publishWithoutDetailsRejected() {
            Long recipeId = recipeService.create(bareReq(), 1L);

            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.publish(recipeId, 1L));
            assertEquals(20004, e.getCode());
        }

        @Test
        void publishSetsStatusAndPublishTimeOnce() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            RecipeStateRespDTO first = recipeService.publish(recipeId, 1L);
            assertEquals(2, first.status());
            assertNotNull(first.publishTime());

            // 再次保存已发布菜谱即时生效且保留发布时间;重复发布报 20003
            recipeService.save(recipeId, fullReq(), 1L);
            assertEquals(2, loadRecipe(recipeId).getStatus());
            assertNotNull(loadRecipe(recipeId).getPublishTime());

            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.publish(recipeId, 1L));
            assertEquals(20003, e.getCode());
        }

        @Test
        void publishByNonAuthorDenied() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.publish(recipeId, 2L));
            assertEquals(20001, e.getCode());
        }
    }

    @Nested
    class Detail {

        @Test
        void draftInvisibleToOthers() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.detail(recipeId, 2L));
            assertEquals(20001, e.getCode());
        }

        @Test
        void detailReturnsOrderedItemsAndResolvedUrl() {
            FileMetaDO cover = new FileMetaDO();
            cover.setStorageType(1);
            cover.setStorageKey("public/2026/12/02/test-cover.jpg");
            cover.setVisibility(1);
            cover.setContentType("image/jpeg");
            cover.setFileSize(100L);
            cover.setBizType("recipe_cover");
            cover.setCreateBy(1L);
            fileMetaMapper.insert(cover);

            RecipeSaveReqDTO req = new RecipeSaveReqDTO("排序菜谱", null, cover.getId(), null, null, null, null,
                    List.of(11L, 12L), null,
                    List.of(new RecipeSaveReqDTO.IngredientItem("土豆", "适量", null, 1L)),
                    List.of(new RecipeSaveReqDTO.ToolItem("炒锅"), new RecipeSaveReqDTO.ToolItem("菜刀")),
                    List.of(new RecipeSaveReqDTO.StepItem("第一步", null, 2, null),
                            new RecipeSaveReqDTO.StepItem("第二步", null, 3, null)));
            Long recipeId = recipeService.create(req, 1L);

            RecipeDetailRespDTO detail = recipeService.detail(recipeId, 1L);

            assertEquals("排序菜谱", detail.title());
            assertNotNull(detail.coverUrl());
            assertTrue(detail.coverUrl().contains("public/"));
            assertEquals(2, detail.steps().size());
            assertEquals("第一步", detail.steps().get(0).description());
            assertEquals(1, detail.steps().get(0).stepNo());
            assertEquals(2, detail.tools().size());
            assertEquals(List.of(11L, 12L), detail.tagIds());
        }

        @Test
        void publishedReadableByOthers() {
            Long recipeId = recipeService.create(fullReq(), 1L);
            recipeService.publish(recipeId, 1L);

            RecipeDetailRespDTO detail = recipeService.detail(recipeId, 2L);
            assertEquals(2, detail.status());
        }
    }

    @Nested
    class Lists {

        @Test
        void pagePublishedExcludesDraftsAndOrdersByPublishTimeDesc() {
            Long older = recipeService.create(fullReq(), 1L);
            recipeService.publish(older, 1L);
            Long newer = recipeService.create(fullReq(), 1L);
            recipeService.publish(newer, 1L);
            recipeService.create(fullReq(), 1L); // 草稿,不入列表

            PageRespDTO<RecipeItemRespDTO> page = recipeService.pagePublished(new RecipePageReqDTO(null, null, null, 1, 10));

            assertTrue(page.total() >= 2);
            assertEquals(2, page.list().size());
            assertEquals(newer, page.list().get(0).recipeId());
            assertNotNull(page.list().get(0).publishTime());
        }

        @Test
        void myListsBothStatusesForAuthor() {
            Long draftId = recipeService.create(bareReq(), 1L);
            Long publishedId = recipeService.create(fullReq(), 1L);
            recipeService.publish(publishedId, 1L);

            PageRespDTO<RecipeItemRespDTO> all = recipeService.my(null, PageReqDTO.of(1, 10), 1L);
            assertEquals(2, all.total());
            assertTrue(all.list().stream().anyMatch(i -> i.recipeId().equals(draftId) && i.status().equals(1)));

            PageRespDTO<RecipeItemRespDTO> drafts = recipeService.my(1, PageReqDTO.of(1, 10), 1L);
            assertEquals(1, drafts.total());
            assertEquals(draftId, drafts.list().get(0).recipeId());
        }
    }

    @Nested
    class Delete {

        @Test
        void deleteLogicallyRemovesRecipeAndDetails() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            recipeService.delete(recipeId, 1L);

            assertNull(loadRecipe(recipeId));
            assertEquals(0, activeIngredients(recipeId).size());
            assertEquals(0, stepMapper.selectCount(new LambdaQueryWrapper<RecipeStepDO>()
                    .eq(RecipeStepDO::getRecipeId, recipeId)));
        }

        @Test
        void deleteByNonAuthorDenied() {
            Long recipeId = recipeService.create(fullReq(), 1L);

            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.delete(recipeId, 2L));
            assertEquals(20001, e.getCode());
        }

        @Test
        void deleteMissingRecipeReturns20000() {
            BusinessException e = assertThrows(BusinessException.class,
                    () -> recipeService.delete(99999L, 1L));
            assertEquals(20000, e.getCode());
        }
    }
}
