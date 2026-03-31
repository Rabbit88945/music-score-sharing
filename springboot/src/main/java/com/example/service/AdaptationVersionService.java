package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.AdaptationVersion;
import com.example.mapper.AdaptationVersionMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 改编版本业务处理
 */
@Service
public class AdaptationVersionService {

    @Resource
    private AdaptationVersionMapper adaptationVersionMapper;

    /**
     * 新增
     */
    public void add(AdaptationVersion adaptationVersion) {
        adaptationVersion.setCreateTime(DateUtil.parse(DateUtil.now()));
        adaptationVersion.setStatus("待审核");
        // 如果没有设置层级，根据父 ID 计算层级
        if (adaptationVersion.getLevel() == null) {
            if (adaptationVersion.getParentId() != null) {
                AdaptationVersion parent = adaptationVersionMapper.selectById(adaptationVersion.getParentId());
                if (parent != null) {
                    adaptationVersion.setLevel(parent.getLevel() + 1);
                } else {
                    adaptationVersion.setLevel(0);
                }
            } else {
                adaptationVersion.setLevel(0);
            }
        }
        adaptationVersionMapper.insert(adaptationVersion);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        adaptationVersionMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(AdaptationVersion adaptationVersion) {
        adaptationVersionMapper.updateById(adaptationVersion);
    }

    /**
     * 根据 ID 查询
     */
    public AdaptationVersion selectById(Integer id) {
        return adaptationVersionMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<AdaptationVersion> selectAll(AdaptationVersion adaptationVersion) {
        return adaptationVersionMapper.selectAll(adaptationVersion);
    }

    /**
     * 分页查询
     */
    public PageInfo<AdaptationVersion> selectPage(AdaptationVersion adaptationVersion, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdaptationVersion> list = adaptationVersionMapper.selectAll(adaptationVersion);
        return PageInfo.of(list);
    }

    /**
     * 根据乐谱 ID 查询所有已通过的版本（包括递归子版本）
     */
    public List<AdaptationVersion> selectByGoodsId(Integer goodsId) {
        return adaptationVersionMapper.selectDescendants(goodsId, null);
    }

    /**
     * 递归查询后代版本（用于构建树形结构）
     */
    public List<AdaptationVersion> selectDescendants(Integer goodsId, Integer rootId) {
        return adaptationVersionMapper.selectDescendants(goodsId, rootId);
    }

    /**
     * 根据父 ID 查询子版本
     */
    public List<AdaptationVersion> selectByParentId(Integer parentId) {
        return adaptationVersionMapper.selectByParentId(parentId);
    }

    /**
     * 构建版本树（递归查询并组装树形结构）
     */
    public List<AdaptationVersion> buildVersionTree(Integer goodsId) {
        // 查询所有已通过的版本
        List<AdaptationVersion> allVersions = adaptationVersionMapper.selectDescendants(goodsId, null);
        
        // 找到根版本（level=0 的版本）
        List<AdaptationVersion> rootVersions = new ArrayList<>();
        for (AdaptationVersion version : allVersions) {
            if (version.getLevel() == 0 || version.getParentId() == null) {
                rootVersions.add(version);
            }
        }
        
        // 为每个根版本构建子树
        for (AdaptationVersion root : rootVersions) {
            buildSubTree(root, allVersions);
        }
        
        return rootVersions;
    }

    /**
     * 递归构建子树
     */
    private void buildSubTree(AdaptationVersion parent, List<AdaptationVersion> allVersions) {
        List<AdaptationVersion> children = new ArrayList<>();
        for (AdaptationVersion version : allVersions) {
            if (parent.getId().equals(version.getParentId())) {
                children.add(version);
            }
        }
        // 递归处理子节点
        for (AdaptationVersion child : children) {
            buildSubTree(child, allVersions);
        }
    }

    /**
     * 审核通过
     */
    public void approve(Integer id, Integer reviewerId, String reviewerName, String adminComment) {
        adaptationVersionMapper.approve(id, reviewerId, reviewerName, adminComment);
    }

    /**
     * 审核拒绝
     */
    public void reject(Integer id, Integer reviewerId, String reviewerName, String adminComment) {
        adaptationVersionMapper.reject(id, reviewerId, reviewerName, adminComment);
    }
}
