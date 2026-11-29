package com.delta.rent.service;

import com.delta.rent.common.BusinessException;
import com.delta.rent.entity.BannerEntity;
import com.delta.rent.mapper.BannerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 首页轮播图服务。
 */
@Service
public class BannerService {

    /** 轮播图 Mapper */
    @Resource
    private BannerMapper bannerMapper;

    /**
     * 查询轮播图。
     *
     * @param status 状态，null 全部
     * @return 列表
     */
    public List<BannerEntity> list(Integer status) {
        return bannerMapper.selectList(status);
    }

    /**
     * 新增轮播图。
     *
     * @param banner 轮播图
     * @return 轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public BannerEntity create(BannerEntity banner) {
        if (banner.getImageUrl() == null || banner.getImageUrl().length() == 0) {
            throw new BusinessException("请上传轮播图图片");
        }
        if (banner.getStatus() == null) banner.setStatus(1);
        if (banner.getSort() == null) banner.setSort(0);
        bannerMapper.insert(banner);
        return banner;
    }

    /**
     * 编辑轮播图。
     *
     * @param id     主键
     * @param banner 轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, BannerEntity banner) {
        BannerEntity exists = bannerMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("轮播图不存在");
        }
        banner.setId(id);
        if (banner.getStatus() == null) banner.setStatus(exists.getStatus());
        if (banner.getSort() == null) banner.setSort(exists.getSort());
        bannerMapper.update(banner);
    }

    /**
     * 删除轮播图。
     *
     * @param id 主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        bannerMapper.delete(id);
    }
}
