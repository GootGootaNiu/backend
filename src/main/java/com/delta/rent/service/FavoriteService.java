package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.entity.FavoriteEntity;
import com.delta.rent.entity.GoodsEntity;
import com.delta.rent.mapper.FavoriteMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 收藏服务。
 */
@Service
public class FavoriteService {

    /** 收藏 Mapper */
    @Resource
    private FavoriteMapper favoriteMapper;

    /**
     * 切换收藏状态。
     *
     * @param userId  用户 ID
     * @param goodsId 商品 ID
     * @return true 表示已收藏
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean toggle(Long userId, Long goodsId) {
        if (favoriteMapper.count(userId, goodsId) > 0) {
            favoriteMapper.delete(userId, goodsId);
            return false;
        }
        FavoriteEntity favorite = new FavoriteEntity();
        favorite.setUserId(userId);
        favorite.setGoodsId(goodsId);
        favoriteMapper.insert(favorite);
        return true;
    }

    /**
     * 我的收藏商品 ID。
     *
     * @param userId 用户 ID
     * @return ID 列表
     */
    public List<Long> ids(Long userId) {
        return favoriteMapper.selectGoodsIds(userId);
    }

    /**
     * 收藏商品分页。
     *
     * @param userId 用户 ID
     * @param type   类型
     * @param page   页码
     * @param size   条数
     * @return 商品分页
     */
    public PageResult<GoodsEntity> page(Long userId, String type, int page, int size) {
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 12 : Math.min(size, 50);
        long total = favoriteMapper.countGoodsPage(userId, type);
        List<GoodsEntity> list = favoriteMapper.selectGoodsPage(userId, type, (safePage - 1) * safeSize, safeSize);
        return new PageResult<GoodsEntity>(total, list, safePage, safeSize);
    }
}
