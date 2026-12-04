package com.assistant.cook.common.service;

import com.assistant.cook.common.dto.PageRespDTO;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.ErrorCode;
import com.assistant.cook.common.entity.BaseDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * Service 基类:轻量封装单表通用查询逻辑与分页响应组装,业务方法仍写在各 ServiceImpl 中。
 *
 * <p>用法:实现类 {@code extends BaseServiceImpl<UserMapper, UserDO>} 并实现对应业务接口,
 * Spring 会按泛型参数自动注入对应 Mapper。本基类刻意不提供 CRUD 全家桶与缓存
 * (MyBatis-Plus 的 IService/ServiceImpl 体系),保持项目「纯接口 + 实现类」风格。</p>
 *
 * <p>说明:因泛型基类不便统一走子类构造器注入,Mapper 采用字段注入;
 * 其余业务依赖仍建议在各 ServiceImpl 用构造器注入。</p>
 *
 * @param <M> 该服务对应的 Mapper 类型
 * @param <T> 该服务操作的 DO 类型,须继承 BaseDO
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T extends BaseDO> {

    /** 泛型注入的 Mapper,子类直接使用 */
    @Autowired
    protected M baseMapper;

    /**
     * @description 按 id 查记录,不存在时抛业务异常。DO 继承 AuditBaseDO 时,
     *              已逻辑删除的记录由 @TableLogic 自动过滤,同样视为不存在
     *              (只创建型表 DO 继承 CreateBaseDO,无逻辑删除语义,仅按物理存在判断)
     * @param id       主键
     * @param notFound 未命中时抛出的错误码(如各模块 ErrorCode 枚举中的"不存在")
     * @return 命中的记录,必非空
     */
    protected T requireById(Long id, ErrorCode notFound) {
        T record = baseMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(notFound);
        }
        return record;
    }

    /**
     * @description 按 id 查记录,不做兜底断言
     * @return 记录;不存在时为 null。DO 继承 AuditBaseDO 时,
     *         已逻辑删除的记录由 @TableLogic 自动过滤,同样返回 null
     */
    protected T findById(Long id) {
        return baseMapper.selectById(id);
    }

    /**
     * @description 将 ORM 分页结果组装为分页响应:total / pageNum / pageSize 骨架取自分页对象,
     *              页元素原样带出,元素到出参类型的映射由调用方先行完成(convert 或 stream map)
     * @param page ORM 分页结果,页元素须已是出参类型
     * @return 分页响应体
     */
    protected <R> PageRespDTO<R> toPageResponse(IPage<R> page) {
        List<R> records = page.getRecords();
        return PageRespDTO.of(records == null ? List.of() : records,
                page.getTotal(), page.getCurrent(), page.getSize());
    }
}
