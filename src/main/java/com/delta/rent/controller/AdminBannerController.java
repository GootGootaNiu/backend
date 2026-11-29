package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.Result;
import com.delta.rent.entity.BannerEntity;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.BannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 管理端轮播图接口。
 */
@Api(tags = "13-轮播图管理")
@RequireRole(UserRole.ADMIN)
@RestController
@RequestMapping("/api/admin/banners")
public class AdminBannerController {

    /** 轮播图服务 */
    @Resource
    private BannerService bannerService;

    /**
     * 全部轮播图。
     *
     * @return 列表
     */
    @ApiOperation("轮播图列表")
    @GetMapping
    public Result<List<BannerEntity>> list() {
        return Result.ok(bannerService.list(null));
    }

    /**
     * 新增轮播图。
     *
     * @param banner 轮播图
     * @return 轮播图
     */
    @ApiOperation("新增轮播图")
    @PostMapping
    public Result<BannerEntity> create(@RequestBody BannerEntity banner) {
        return Result.ok(bannerService.create(banner));
    }

    /**
     * 编辑轮播图。
     *
     * @param id     主键
     * @param banner 轮播图
     * @return 操作结果
     */
    @ApiOperation("编辑轮播图")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BannerEntity banner) {
        bannerService.update(id, banner);
        return Result.ok();
    }

    /**
     * 删除轮播图。
     *
     * @param id 主键
     * @return 操作结果
     */
    @ApiOperation("删除轮播图")
    @PostMapping("/{id}/delete")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.ok();
    }
}
