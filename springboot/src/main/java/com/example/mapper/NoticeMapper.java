package com.example.mapper;

import com.example.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 公告数据库操作接口
 */
@Mapper
public interface NoticeMapper {

    /**
     * 新增公告
     */
    void insert(Notice notice);

    /**
     * 删除公告
     */
    void deleteById(Integer id);

    /**
     * 更新公告
     */
    void updateById(Notice notice);

    /**
     * 根据 ID 查询公告
     */
    Notice selectById(Integer id);

    /**
     * 查询所有公告
     */
    List<Notice> selectAll(Notice notice);
}
