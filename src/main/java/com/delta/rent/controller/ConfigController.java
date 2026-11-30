package com.delta.rent.controller;

import com.delta.rent.common.Result;
import com.delta.rent.service.ConfigService;
import com.delta.rent.vo.ConfigVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


/**
 * 公共配置接口。
 */
@Api(tags = "08-公共配置")
@RestController
@RequestMapping("/api/config")
public class ConfigController {

    /** 配置服务 */
    @Resource
    private ConfigService configService;

    /**
     * 获取前端公开配置（抽佣比例、自动确认时间、风险提示）。
     *
     * @return 公开配置
     */
    @ApiOperation("公开配置")
    @GetMapping("/public")
    public Result<ConfigVO> publicConfig() {
        return Result.ok(configService.getPublicConfig());
    }
}
