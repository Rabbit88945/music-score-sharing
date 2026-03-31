package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.RevisionSuggestion;
import com.example.mapper.RevisionSuggestionMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 修订建议业务处理
 */
@Service
public class RevisionSuggestionService {

    @Resource
    private RevisionSuggestionMapper revisionSuggestionMapper;

    /**
     * 新增
     */
    public void add(RevisionSuggestion revisionSuggestion) {
        revisionSuggestion.setCreateTime(DateUtil.parse(DateUtil.now()));
        revisionSuggestion.setStatus("待审核");
        revisionSuggestionMapper.insert(revisionSuggestion);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        revisionSuggestionMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(RevisionSuggestion revisionSuggestion) {
        revisionSuggestionMapper.updateById(revisionSuggestion);
    }

    /**
     * 根据 ID 查询
     */
    public RevisionSuggestion selectById(Integer id) {
        return revisionSuggestionMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<RevisionSuggestion> selectAll(RevisionSuggestion revisionSuggestion) {
        return revisionSuggestionMapper.selectAll(revisionSuggestion);
    }

    /**
     * 分页查询
     */
    public PageInfo<RevisionSuggestion> selectPage(RevisionSuggestion revisionSuggestion, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<RevisionSuggestion> list = revisionSuggestionMapper.selectAll(revisionSuggestion);
        return PageInfo.of(list);
    }

    /**
     * 根据乐谱 ID 查询
     */
    public List<RevisionSuggestion> selectByGoodsId(Integer goodsId) {
        return revisionSuggestionMapper.selectByGoodsId(goodsId);
    }

    /**
     * 审核通过
     */
    public void approve(Integer id, Integer reviewerId, String reviewerName, String adminComment) {
        revisionSuggestionMapper.approve(id, reviewerId, reviewerName, adminComment);
    }

    /**
     * 审核拒绝
     */
    public void reject(Integer id, Integer reviewerId, String reviewerName, String adminComment) {
        revisionSuggestionMapper.reject(id, reviewerId, reviewerName, adminComment);
    }
}
