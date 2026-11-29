package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.dto.GoodsAuditDTO;
import com.delta.rent.dto.GoodsCreateDTO;
import com.delta.rent.dto.GoodsQueryDTO;
import com.delta.rent.dto.PageQueryDTO;
import com.delta.rent.entity.GoodsEntity;
import com.delta.rent.vo.GoodsVO;

/**
 * 商品服务接口。
 */
public interface GoodsService {

    /**
     * 前台商品列表（只返回已上架）。
     *
     * @param query 查询参数
     * @return 商品分页
     */
    PageResult<GoodsVO> list(GoodsQueryDTO query);

    /**
     * 商品详情。
     *
     * @param id 商品 ID
     * @return 商品详情
     */
    GoodsVO detail(Long id);

    /**
     * 供方发布商品。
     *
     * @param supplierId 供方 ID
     * @param dto        商品参数
     * @return 商品详情
     */
    GoodsVO create(Long supplierId, GoodsCreateDTO dto);

    /**
     * 管理员发布商品，可直接上架并指定供方。
     *
     * @param adminId 管理员 ID
     * @param dto     商品参数
     * @return 商品详情
     */
    GoodsVO adminCreate(Long adminId, GoodsCreateDTO dto);

    /**
     * 管理员冻结商品：前台隐藏、不能新建订单，已有订单继续履约。
     *
     * @param adminId 管理员 ID
     * @param id      商品 ID
     */
    void freeze(Long adminId, Long id);

    /**
     * 管理员强制下架商品，卖家不能自行恢复。
     *
     * @param adminId 管理员 ID
     * @param id      商品 ID
     */
    void forceOff(Long adminId, Long id);

    /**
     * 供方编辑商品。
     *
     * @param supplierId 供方 ID
     * @param id         商品 ID
     * @param dto        商品参数
     * @return 商品详情
     */
    GoodsVO update(Long supplierId, Long id, GoodsCreateDTO dto);

    /**
     * 供方下架商品。
     *
     * @param supplierId 供方 ID
     * @param id         商品 ID
     */
    void offShelf(Long supplierId, Long id);

    /**
     * 供方我的商品。
     *
     * @param supplierId 供方 ID
     * @param status     状态
     * @param query      分页
     * @return 商品分页
     */
    PageResult<GoodsVO> myGoods(Long supplierId, String status, PageQueryDTO query);

    /**
     * 管理员商品列表。
     *
     * @param status  状态
     * @param keyword 关键词
     * @param query   分页
     * @return 商品分页
     */
    PageResult<GoodsVO> adminList(String status, String keyword, PageQueryDTO query);

    /**
     * 我的收藏商品。
     *
     * @param userId 用户 ID
     * @param type   商品类型
     * @param query  分页
     * @return 商品分页
     */
    PageResult<GoodsVO> favoriteGoods(Long userId, String type, PageQueryDTO query);

    /**
     * 商品实体转 VO。
     *
     * @param goods 商品
     * @return 商品 VO
     */
    GoodsVO toVO(GoodsEntity goods);

    /**
     * 管理员审核商品。
     *
     * @param id  商品 ID
     * @param dto 审核参数
     */
    void audit(Long id, GoodsAuditDTO dto);

    /**
     * 管理员设置置顶权重。
     *
     * @param id     商品 ID
     * @param weight 权重
     */
    void top(Long id, Integer weight);

    /**
     * 获取商品实体，供订单服务校验使用。
     *
     * @param id 商品 ID
     * @return 商品实体
     */
    GoodsEntity getEntity(Long id);
}
