package com.delta.rent.controller;

import com.delta.rent.common.Result;
import com.delta.rent.entity.TagEntity;
import com.delta.rent.service.TagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公开标签接口。
 */
@Api(tags = "10-标签")
@RestController
@RequestMapping("/api/tags")
public class TagController {

    /** 标签服务 */
    @Resource
    private TagService tagService;

    /**
     * 启用中的标签。
     *
     * @return 标签列表
     */
    @ApiOperation("启用标签")
    @GetMapping
    public Result<List<TagEntity>> list() {
        return Result.ok(tagService.list(1));
    }
}
