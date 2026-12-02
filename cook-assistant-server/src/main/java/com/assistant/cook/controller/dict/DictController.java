package com.assistant.cook.controller.dict;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.util.CodeUtils;
import com.assistant.cook.service.DictDataService;
import com.assistant.cook.dto.dict.DictDataRespDTO;
import jakarta.validation.constraints.NotEmpty;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 字典只读查询接口:HTTP 一律 200,错误语义由返回体 code 表达。
 */
@RestController
@Validated
@Tag(name = "字典", description = "字典树只读查询,无需登录")
public class DictController {

    private final DictDataService dictDataService;

    public DictController(DictDataService dictDataService) {
        this.dictDataService = dictDataService;
    }

    /**
     * @description 按类型编码查询字典整树(严格语义):类型不存在或停用返回 70001
     * @param type 字典类型编码,如 ingredient_unit
     * @return data=字典项整树列表,children 嵌套
     */
    @Operation(summary = "按类型查询字典整树", description = "严格语义:类型不存在或停用返回业务码 70001")
    @GetMapping("/dict/data")
    public ApiResponse<List<DictDataRespDTO>> byType(@RequestParam("type") String type) {
        return ApiResponse.ok(dictDataService.listByTypeCode(type));
    }

    /**
     * @description 批量查询多个字典类型整树(容错语义):未知或停用类型返回空列表
     * @param types 逗号分隔的字典类型编码,如 recipe_category,difficulty
     * @return data=key=类型编码,value=该类型整树
     */
    @Operation(summary = "批量查询多个字典类型整树", description = "容错语义:未知或停用的类型返回空列表,不报错")
    @GetMapping("/dict/data/batch")
    public ApiResponse<Map<String, List<DictDataRespDTO>>> batch(
            @RequestParam("types") @NotEmpty(message = "types 不能为空") String types) {
        return ApiResponse.ok(dictDataService.listByTypeCodes(CodeUtils.split(types)));
    }
}
