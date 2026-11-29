package com.delta.rent.service;

import com.delta.rent.common.BusinessException;
import com.delta.rent.entity.TagEntity;
import com.delta.rent.mapper.GoodsMapper;
import com.delta.rent.mapper.TagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 商品标签服务。
 */
@Service
public class TagService {

    /** 标签 Mapper */
    @Resource
    private TagMapper tagMapper;

    /** 商品 Mapper，用于删除前的绑定校验 */
    @Resource
    private GoodsMapper goodsMapper;

    /**
     * 查询标签列表。
     *
     * @param enabled 是否启用，null 返回全部
     * @return 标签列表
     */
    public List<TagEntity> list(Integer enabled) {
        return tagMapper.selectList(enabled);
    }

    /**
     * 新增标签。
     *
     * @param tag 标签
     * @return 标签
     */
    @Transactional(rollbackFor = Exception.class)
    public TagEntity create(TagEntity tag) {
        if (tagMapper.countByName(tag.getName()) > 0) {
            throw new BusinessException("标签名称已存在");
        }
        if (tag.getEnabled() == null) {
            tag.setEnabled(1);
        }
        if (tag.getSort() == null) {
            tag.setSort(0);
        }
        tagMapper.insert(tag);
        return tag;
    }

    /**
     * 编辑标签。
     *
     * @param id  标签 ID
     * @param tag 标签
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TagEntity tag) {
        TagEntity exists = tagMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("标签不存在");
        }
        tag.setId(id);
        if (tag.getEnabled() == null) {
            tag.setEnabled(exists.getEnabled());
        }
        if (tag.getSort() == null) {
            tag.setSort(exists.getSort());
        }
        tagMapper.update(tag);
    }

    /**
     * 删除标签，已绑定商品时禁止删除。
     *
     * @param id 标签 ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        TagEntity tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        if (goodsMapper.countByTag(tag.getName()) > 0) {
            throw new BusinessException("该标签已绑定商品，请先解绑或改为禁用");
        }
        tagMapper.delete(id);
    }
}
