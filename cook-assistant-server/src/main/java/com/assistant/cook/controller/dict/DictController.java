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

@RestController
@Validated
@Tag(name = "字典", description = "字典树只读查询,无需登录")
public class DictController {

    private final DictDataService dictDataService;

    public DictController(DictDataService dictDataService) {
        this.dictDataService = dictDataService;
    }

    @Operation(summary = "按类型查询字典整树",
            description = "严格语义:类型不存在或停用即报错;type 为字典类型编码,如 ingredient_unit")
    @GetMapping("/dict/data")
    public ApiResponse<List<DictDataRespDTO>> byType(@RequestParam("type") String type) {
        return ApiResponse.ok(dictDataService.listByTypeCode(type));
    }

    @Operation(summary = "批量查询多个字典类型整树",
            description = "容错语义:未知或停用的类型返回空列表,不报错;types 为逗号分隔的类型编码,如 recipe_category,difficulty")
    @GetMapping("/dict/data/batch")
    public ApiResponse<Map<String, List<DictDataRespDTO>>> batch(
            @RequestParam("types") @NotEmpty(message = "types 不能为空") String types) {
        return ApiResponse.ok(dictDataService.listByTypeCodes(CodeUtils.split(types)));
    }
}
