package com.assistant.cook.service;

import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.entity.RecipeTagDO;
import com.assistant.cook.enums.RecipeStatusEnums;
import com.assistant.cook.mapper.RecipeTagMapper;
import com.assistant.cook.service.impl.RecipeTagServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 标签批量组装纯单测:mapper 按 recipeId in 查询的结果分组回填副本,覆盖分组回填、缺标签置空列表与空入参透传;
 * baseMapper 为基类泛型字段,由测试侧反射注入。
 */
class RecipeTagServiceImplTest {

    private RecipeTagMapper mapper;

    private RecipeTagServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(RecipeTagMapper.class);
        service = new RecipeTagServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    /** 构造一条 SQL 直出的摘要行:tags 为 null */
    private RecipeItemRespDTO item(Long id) {
        return new RecipeItemRespDTO(id, "标题", 1L, null, 2, 30, 301L, 101L, null,
                RecipeStatusEnums.PUBLISHED.getValue(),
                LocalDateTime.of(2026, 12, 1, 12, 0), "作者");
    }

    private RecipeTagDO tagRow(long recipeId, long dictDataId) {
        RecipeTagDO row = new RecipeTagDO();
        row.setRecipeId(recipeId);
        row.setDictDataId(dictDataId);
        return row;
    }

    @Test
    void attachTagsFillsTagsByRecipeId() {
        when(mapper.selectList(any())).thenReturn(
                List.of(tagRow(5L, 201L), tagRow(5L, 204L), tagRow(6L, 202L)));

        List<RecipeItemRespDTO> filled = service.attachTags(List.of(item(5L), item(6L), item(7L)));

        assertEquals(List.of(201L, 204L), filled.get(0).tags(), "标签应按 recipeId 分组回填");
        assertEquals(5L, filled.get(0).recipeId(), "副本应保留原有字段");
        assertEquals(List.of(202L), filled.get(1).tags(), "多谱条目应各回填各自的标签");
        assertEquals(List.of(), filled.get(2).tags(), "无标签条目的 tags 应置空列表(缺键即无数据)");
    }

    @Test
    void attachTagsPassesThroughBlankInput() {
        assertEquals(List.of(), service.attachTags(List.of()), "空入参原样返回,不触发查询");
        assertNull(service.attachTags(null), "null 入参原样返回,不触发查询");
    }
}
