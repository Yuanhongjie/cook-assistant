package com.assistant.cook.dto.recipe;

import com.assistant.cook.common.dto.PageReqDTO;

/**
 * @description 菜谱广场分页查询入参:筛选条件 + 分页公共参数一体绑定(GET/POST 查询串均可)
 */
public record RecipePageReqDTO(Long categoryId, Long difficultyId, String keyword,
                                    Integer pageNum, Integer pageSize) {

    public RecipePageReqDTO {
        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }
    }

    /**
     * @description 取分页公共参数(缺省与边界由 PageReqDTO 紧凑构造器收敛)
     */
    public PageReqDTO page() {
        return new PageReqDTO(pageNum, pageSize);
    }
}
