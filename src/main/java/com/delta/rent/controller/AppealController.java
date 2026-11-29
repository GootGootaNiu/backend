package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.AppealCreateDTO;
import com.delta.rent.dto.AppealQueryDTO;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.AppealService;
import com.delta.rent.vo.AppealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 申诉接口：买家/供方提交申诉、查询自己的申诉。
 */
@Api(tags = "05-申诉")
@RestController
@RequestMapping("/api/appeals")
public class AppealController {

    /** 申诉服务 */
    @Resource
    private AppealService appealService;

    /**
     * 提交申诉。
     *
     * @param dto 申诉参数
     * @return 申诉详情
     */
    @ApiOperation("提交申诉")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @PostMapping
    public Result<AppealVO> create(@Valid @RequestBody AppealCreateDTO dto) {
        return Result.ok(appealService.create(UserContext.requireUserId(), dto));
    }

    /**
     * 我的申诉。
     *
     * @param query 查询参数
     * @return 申诉分页
     */
    @ApiOperation("我的申诉")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @GetMapping("/my")
    public Result<PageResult<AppealVO>> my(AppealQueryDTO query) {
        return Result.ok(appealService.myAppeals(UserContext.requireUserId(), query));
    }
}
