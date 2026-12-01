package com.assistant.cook.controller.dict;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.service.DictService;
import com.assistant.cook.dto.dict.DictDataRespDTO;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 字典只读查询接口(docs/字典模块设计.md 第 6 节)。
 * 约定:HTTP 一律 200,错误语义由返回体 code 表达。
 */
@RestController
@Validated
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    /**
     * 按类型编码查询字典整树(严格语义):类型不存在或停用返回 70001。
     *
     * @param type 字典类型编码,如 ingredient_unit
     */
    @GetMapping("/dict/data")
    public ApiResponse<List<DictDataRespDTO>> byType(@RequestParam("type") String type) {
        return ApiResponse.ok(dictService.listByTypeCode(type));
    }

    /**
     * 批量查询多个字典类型整树(容错语义):未知或停用类型返回空列表。
     *
     * @param types 逗号分隔的字典类型编码,如 recipe_category,difficulty
     */
    @GetMapping("/dict/data/batch")
    public ApiResponse<Map<String, List<DictDataRespDTO>>> batch(
            @RequestParam("types") @NotEmpty(message = "types 不能为空") String types) {
        List<String> typeCodes = Arrays.stream(types.split(","))
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .toList();
        return ApiResponse.ok(dictService.listByTypeCodes(typeCodes));
    }
}
