package com.example.mapper;

import com.example.entity.RevisionSuggestion;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 修订建议 Mapper
 */
public interface RevisionSuggestionMapper {

    /**
     * 新增
     */
    int insert(RevisionSuggestion revisionSuggestion);

    /**
     * 删除
     */
    int deleteById(Integer id);

    /**
     * 修改
     */
    int updateById(RevisionSuggestion revisionSuggestion);

    /**
     * 根据 ID 查询
     */
    @Select("select * from revision_suggestion where id = #{id}")
    RevisionSuggestion selectById(Integer id);

    /**
     * 查询所有（带条件）
     */
    List<RevisionSuggestion> selectAll(RevisionSuggestion revisionSuggestion);

    /**
     * 根据乐谱 ID 查询
     */
    @Select("select * from revision_suggestion where goods_id = #{goodsId} order by create_time desc")
    List<RevisionSuggestion> selectByGoodsId(@Param("goodsId") Integer goodsId);

    /**
     * 审核通过
     */
    @Update("update revision_suggestion set status = '已通过', review_time = NOW(), reviewer_id = #{reviewerId}, reviewer_name = #{reviewerName}, admin_comment = #{adminComment} where id = #{id}")
    int approve(@Param("id") Integer id, @Param("reviewerId") Integer reviewerId, @Param("reviewerName") String reviewerName, @Param("adminComment") String adminComment);

    /**
     * 审核拒绝
     */
    @Update("update revision_suggestion set status = '已拒绝', review_time = NOW(), reviewer_id = #{reviewerId}, reviewer_name = #{reviewerName}, admin_comment = #{adminComment} where id = #{id}")
    int reject(@Param("id") Integer id, @Param("reviewerId") Integer reviewerId, @Param("reviewerName") String reviewerName, @Param("adminComment") String adminComment);
}
