package com.assistant.cook.service;

import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.enums.RecipeStatusEnums;
import com.assistant.cook.mapper.RecipeMapper;
import com.assistant.cook.service.impl.RecipeServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 已发布菜谱分页纯单测:分页查询 XML 直出 DTO 后委托标签域批量组装,覆盖入参透传、组装委托与返回体骨架;
 * SQL 语义与分页插件行为属真实环境验证范畴(见 02 测试规范),baseMapper 为基类泛型字段,由测试侧反射注入。
 */
class RecipeServiceImplTest {

    private RecipeMapper mapper;

    private RecipeTagService tagService;

    private RecipeServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(RecipeMapper.class);
        tagService = mock(RecipeTagService.class);
        service = new RecipeServiceImpl(mock(RecipeIngredientService.class), mock(RecipeToolService.class),
                mock(RecipeStepService.class), tagService, mock(UserIdentityService.class));
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    /** 构造一条 XML 直出的摘要行:tags 为 null,仅设置与分页断言相关的字段 */
    private RecipeItemRespDTO item(Long id) {
        return new RecipeItemRespDTO(id, "红烧排骨", 2L, "浓油赤酱",
                3, 60, 302L, 101L, null,
                RecipeStatusEnums.PUBLISHED.getValue(),
                LocalDateTime.of(2026, 12, 1, 12, 0), "厨神老王");
    }

    @Test
    void pagePublishedPassesConditionsAndDelegatesTagAssembly() {
        Page<RecipeItemRespDTO> queryResult = new Page<>(1, 10);
        queryResult.setRecords(List.of(item(5L)));
        queryResult.setTotal(5);
        when(mapper.selectPublishedPage(any(), eq(RecipeStatusEnums.PUBLISHED.getValue()),
                eq(101L), eq(302L), eq("排骨"))).thenReturn(queryResult);
        when(tagService.attachTags(List.of(item(5L))))
                .thenReturn(List.of(item(5L).withTags(List.of(201L, 204L))));

        PageRespDTO<RecipeItemRespDTO> page = service.pagePublished(
                new RecipePageReqDTO(101L, 302L, "排骨", 1, 10));

        RecipeItemRespDTO entry = page.getList().get(0);
        assertEquals(5L, entry.recipeId(), "列表项应回显菜谱 id");
        assertEquals(2L, entry.coverFileId(), "封面出参应为文件 id");
        assertEquals(List.of(201L, 204L), entry.tags(), "标签应由标签域组装后随返回体透出");
        assertEquals("厨神老王", entry.authorNickname(), "作者昵称应查询直出");
        assertEquals(5, page.getTotal(), "total 应回显分页统计");
    }

    @Test
    void pagePublishedNormalizesBlankKeywordToNull() {
        Page<RecipeItemRespDTO> queryResult = new Page<>(1, 10);
        queryResult.setRecords(List.of());
        when(mapper.selectPublishedPage(any(), eq(RecipeStatusEnums.PUBLISHED.getValue()),
                isNull(), isNull(), isNull())).thenReturn(queryResult);
        when(tagService.attachTags(List.of())).thenReturn(List.of());

        PageRespDTO<RecipeItemRespDTO> page = service.pagePublished(
                new RecipePageReqDTO(null, null, "   ", 1, 10));

        assertEquals(List.of(), page.getList(), "空白关键词归 null 后无匹配应返回空列表");
        assertEquals(0, page.getTotal(), "空页 total 应为 0");
    }
}
