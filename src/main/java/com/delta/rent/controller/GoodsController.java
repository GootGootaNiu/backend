package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.GoodsCreateDTO;
import com.delta.rent.dto.GoodsQueryDTO;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.GoodsService;
import com.delta.rent.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 商品接口：前台列表/详情、供方发布/编辑/下架。
 */
@Api(tags = "02-商品")
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    /** 商品服务 */
    @Resource
    private GoodsService goodsService;

    /**
     * 前台商品列表。
     *
     * @param query 查询参数
     * @return 商品分页
     */
    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<PageResult<GoodsVO>> list(GoodsQueryDTO query) {
        return Result.ok(goodsService.list(query));
    }

    /**
     * 商品详情。
     *
     * @param id 商品 ID
     * @return 商品详情
     */
    @ApiOperation("商品详情")
    @GetMapping("/detail/{id}")
    public Result<GoodsVO> detail(@PathVariable Long id) {
        return Result.ok(goodsService.detail(id));
    }

    /**
     * 供方发布商品。
     *
     * @param dto 商品参数
     * @return 商品详情
     */
    @ApiOperation("发布商品")
    @RequireRole(UserRole.SUPPLIER)
    @PostMapping
    public Result<GoodsVO> create(@Valid @RequestBody GoodsCreateDTO dto) {
        return Result.ok(goodsService.create(UserContext.requireUserId(), dto));
    }

    /**
     * 供方编辑商品。
     *
     * @param id  商品 ID
     * @param dto 商品参数
     * @return 商品详情
     */
    @ApiOperation("编辑商品")
    @RequireRole(UserRole.SUPPLIER)
    @PutMapping("/{id}")
    public Result<GoodsVO> update(@PathVariable Long id, @Valid @RequestBody GoodsCreateDTO dto) {
        return Result.ok(goodsService.update(UserContext.requireUserId(), id, dto));
    }

    /**
     * 供方下架商品。
     *
     * @param id 商品 ID
     * @return 操作结果
     */
    @ApiOperation("下架商品")
    @RequireRole(UserRole.SUPPLIER)
    @PostMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id) {
        goodsService.offShelf(UserContext.requireUserId(), id);
        return Result.ok();
    }

    /**
     * 供方我的商品。
     *
     * @param status 状态
     * @param page   页码
     * @param size   每页条数
     * @return 商品分页
     */
    @ApiOperation("我的商品")
    @RequireRole(UserRole.SUPPLIER)
    @GetMapping("/my")
    public Result<PageResult<GoodsVO>> my(@RequestParam(required = false) String status,
                                          @RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size) {
        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        return Result.ok(goodsService.myGoods(UserContext.requireUserId(), status, query));
    }
}
