package com.assistant.cook.controller.dict;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.errorcode.DictErrorCode;
import com.assistant.cook.service.DictDataService;
import com.assistant.cook.dto.dict.DictDataRespDTO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 字典只读查询接口测试:约定 HTTP 一律 200,错误语义由返回体 code 表达。
 */
@SpringBootTest
@AutoConfigureMockMvc
class DictControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DictDataService dictDataService;

    /** 构建一个叶子字典项节点 */
    private DictDataRespDTO leaf(long id, long parentId, String code, String name, int sort) {
        return new DictDataRespDTO(id, code, name, parentId, sort, null, new ArrayList<>());
    }

    @Test
    void byTypeShouldReturnTreeWithCodeZero() throws Exception {
        DictDataRespDTO root = leaf(501L, 0L, "g", "克", 1);
        root.children().add(leaf(502L, 501L, "kg", "千克", 1));
        given(dictDataService.listByTypeCode("ingredient_unit")).willReturn(List.of(root));

        mockMvc.perform(get("/dict/data").param("type", "ingredient_unit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].dictDataId").value(501))
                .andExpect(jsonPath("$.data[0].code").value("g"))
                .andExpect(jsonPath("$.data[0].name").value("克"))
                .andExpect(jsonPath("$.data[0].parentId").value(0))
                .andExpect(jsonPath("$.data[0].children[0].code").value("kg"))
                .andExpect(jsonPath("$.data[0].children[0].children").isEmpty());
    }

    @Test
    void byTypeShouldReturn70001WhenTypeNotFound() throws Exception {
        given(dictDataService.listByTypeCode("not_exist"))
                .willThrow(new BusinessException(DictErrorCode.DICT_TYPE_NOT_FOUND));

        mockMvc.perform(get("/dict/data").param("type", "not_exist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(70001))
                .andExpect(jsonPath("$.message").value("字典类型不存在或已停用"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void batchShouldNormalizeTypesAndReturnMapOfTrees() throws Exception {
        Map<String, List<DictDataRespDTO>> trees = new LinkedHashMap<>();
        trees.put("recipe_category", List.of(leaf(101L, 0L, "home_cooking", "家常菜", 1)));
        trees.put("difficulty", List.of(leaf(301L, 0L, "easy", "简单", 1),
                leaf(302L, 0L, "medium", "中等", 2), leaf(303L, 0L, "hard", "进阶", 3)));
        given(dictDataService.listByTypeCodes(anyCollection())).willReturn(trees);

        // 空段、空格由 controller 归一化后再传 service
        mockMvc.perform(get("/dict/data/batch").param("types", "recipe_category, difficulty ,"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.recipe_category[0].code").value("home_cooking"))
                .andExpect(jsonPath("$.data.difficulty.length()").value(3));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(dictDataService).listByTypeCodes(captor.capture());
        assertEquals(List.of("recipe_category", "difficulty"), List.copyOf(captor.getValue()));
    }

    @Test
    void batchShouldReturn400WhenTypesMissing() throws Exception {
        mockMvc.perform(get("/dict/data/batch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void batchShouldReturn400WhenTypesBlank() throws Exception {
        mockMvc.perform(get("/dict/data/batch").param("types", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
