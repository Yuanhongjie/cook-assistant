package com.assistant.cook.common.dto;

/**
 * 公共分页查询入参(common/dto,按 00 §1.2「公共字段用组合、不用基类继承」落地):
 * 各模块分页接口以方法参数或内嵌组件复用,页码 / 页大小默认值与边界在此统一收敛。
 *
 * <p>缺省:pageNum=1、pageSize=10;边界:pageNum≥1,1≤pageSize≤50。</p>
 *
 * @param pageNum  页码,从 1 起
 * @param pageSize 每页条数,1 ~ 50
 */
public record PageReqDTO(Integer pageNum, Integer pageSize) {

    /** 单页条数上限,防止异常大页拖垮查询 */
    public static final int MAX_PAGE_SIZE = 50;

    /** 缺省页大小 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    public PageReqDTO {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        if (pageSize > MAX_PAGE_SIZE) {
            pageSize = MAX_PAGE_SIZE;
        }
    }

    /**
     * @description 从散装参数组装(测试或代码内构造场景),缺省与边界规则同紧凑构造器;GET 接口由 Spring 直接绑定本 record,无需手动组装
     */
    public static PageReqDTO of(Integer pageNum, Integer pageSize) {
        return new PageReqDTO(pageNum, pageSize);
    }
}
