package com.assistant.cook.controller;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.entity.RoleDO;
import com.assistant.cook.mapper.RoleMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据库连通性验证接口(临时):查询 role 表验证 HTTP → mapper → MySQL 链路。
 * 登录接口上线后此 Controller 与白名单条目一并移除。
 */
@RestController
public class TestDbController {

    private final RoleMapper roleMapper;

    public TestDbController(RoleMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    @GetMapping("/test/db/roles")
    public ApiResponse<List<RoleDO>> roles() {
        return ApiResponse.ok(roleMapper.selectList(Wrappers.<RoleDO>lambdaQuery().orderByAsc(RoleDO::getSort)));
    }
}
