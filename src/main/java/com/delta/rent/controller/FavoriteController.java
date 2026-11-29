package com.delta.rent.controller;

import com.delta.rent.annotation.RequireRole;
import com.delta.rent.common.PageResult;
import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.enums.UserRole;
import com.delta.rent.service.FavoriteService;
import com.delta.rent.service.GoodsService;
import com.delta.rent.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 收藏接口。
 */
@Api(tags = "07-收藏")
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    /** 收藏服务 */
    @Resource
    private FavoriteService favoriteService;

    /** 商品服务 */
    @Resource
    private GoodsService goodsService;

    /**
     * 我的收藏商品。
     *
     * @param type 类型
     * @param page 页码
     * @param size 条数
     * @return 商品分页
     */
    @ApiOperation("我的收藏")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @GetMapping
    public Result<PageResult<GoodsVO>> page(@RequestParam(required = false) String type,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "12") Integer size) {
        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        return Result.ok(goodsService.favoriteGoods(UserContext.requireUserId(), type, query));
    }

    /**
     * 我的收藏商品 ID。
     *
     * @return ID 列表
     */
    @ApiOperation("收藏商品ID")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @GetMapping("/ids")
    public Result<List<Long>> ids() {
        return Result.ok(favoriteService.ids(UserContext.requireUserId()));
    }

    /**
     * 切换收藏。
     *
     * @param goodsId 商品 ID
     * @return true 已收藏
     */
    @ApiOperation("切换收藏")
    @RequireRole({UserRole.BUYER, UserRole.SUPPLIER})
    @PostMapping("/{goodsId}/toggle")
    public Result<Boolean> toggle(@PathVariable Long goodsId) {
        return Result.ok(favoriteService.toggle(UserContext.requireUserId(), goodsId));
    }
}
