package com.example.mapper;

import com.example.entity.AdaptationVersion;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 改编版本 Mapper
 */
public interface AdaptationVersionMapper {

    /**
     * 新增
     */
    int insert(AdaptationVersion adaptationVersion);

    /**
     * 删除
     */
    int deleteById(Integer id);

    /**
     * 修改
     */
    int updateById(AdaptationVersion adaptationVersion);

    /**
     * 根据 ID 查询
     */
    @Select("select * from adaptation_version where id = #{id}")
    AdaptationVersion selectById(Integer id);

    /**
     * 查询所有（带条件）
     */
    List<AdaptationVersion> selectAll(AdaptationVersion adaptationVersion);

    /**
     * 根据乐谱 ID 查询所有版本（包括递归子版本）
     */
    @Select("SELECT * FROM adaptation_version WHERE goods_id = #{goodsId} AND status = '已通过' ORDER BY level ASC, create_time ASC")
    List<AdaptationVersion> selectByGoodsId(@Param("goodsId") Integer goodsId);

    /**
     * 根据父 ID 查询子版本
     */
    @Select("SELECT * FROM adaptation_version WHERE parent_id = #{parentId} ORDER BY create_time ASC")
    List<AdaptationVersion> selectByParentId(@Param("parentId") Integer parentId);

    /**
     * 递归查询所有后代版本（用于获取完整链式结构）
     */
    @Select("<script>" +
            "SELECT * FROM adaptation_version " +
            "WHERE goods_id = #{goodsId} " +
            "<if test='rootId != null'>AND id != #{rootId}</if>" +
            "AND status = '已通过' " +
            "ORDER BY level ASC, create_time ASC" +
            "</script>")
    List<AdaptationVersion> selectDescendants(@Param("goodsId") Integer goodsId, @Param("rootId") Integer rootId);

    /**
     * 审核通过
     */
    @Update("update adaptation_version set status = '已通过', review_time = NOW(), reviewer_id = #{reviewerId}, reviewer_name = #{reviewerName}, admin_comment = #{adminComment} where id = #{id}")
    int approve(@Param("id") Integer id, @Param("reviewerId") Integer reviewerId, @Param("reviewerName") String reviewerName, @Param("adminComment") String adminComment);

    /**
     * 审核拒绝
     */
    @Update("update adaptation_version set status = '已拒绝', review_time = NOW(), reviewer_id = #{reviewerId}, reviewer_name = #{reviewerName}, admin_comment = #{adminComment} where id = #{id}")
    int reject(@Param("id") Integer id, @Param("reviewerId") Integer reviewerId, @Param("reviewerName") String reviewerName, @Param("adminComment") String adminComment);
}
