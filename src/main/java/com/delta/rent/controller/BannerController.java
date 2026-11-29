package com.delta.rent.controller;

import com.delta.rent.common.Result;
import com.delta.rent.entity.BannerEntity;
import com.delta.rent.service.BannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公开轮播图接口。
 */
@Api(tags = "12-首页轮播图")
@RestController
@RequestMapping("/api/banners")
public class BannerController {

    /** 轮播图服务 */
    @Resource
    private BannerService bannerService;

    /**
     * 启用中的轮播图。
     *
     * @return 列表
     */
    @ApiOperation("启用轮播图")
    @GetMapping
    public Result<List<BannerEntity>> list() {
        return Result.ok(bannerService.list(1));
    }
}
