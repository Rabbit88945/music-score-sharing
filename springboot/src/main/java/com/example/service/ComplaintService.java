package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Complaint;
import com.example.mapper.ComplaintMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * 业务处理
 **/
@Service
public class ComplaintService {

    @Resource
    private ComplaintMapper complaintMapper;

    /**
     * 新增
     */
    public void add(Complaint complaint) {
        complaint.setTime(DateUtil.now());
        complaint.setStatus("待处理");
        complaintMapper.insert(complaint);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        complaintMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Complaint complaint) {
        complaintMapper.updateById(complaint);
    }

    /**
     * 根据ID查询
     */
    public Complaint selectById(Integer id) {
        return complaintMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Complaint> selectAll(Complaint complaint) {
        return complaintMapper.selectAll(complaint);
    }

    /**
     * 分页查询
     */
    public PageInfo<Complaint> selectPage(Complaint complaint, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Complaint> list = complaintMapper.selectAll(complaint);
        return PageInfo.of(list);
    }

    /**
     * 投诉统计分析
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        // 查询所有投诉
        List<Complaint> allComplaints = complaintMapper.selectAll(new Complaint());
        
        // 投诉总数
        int totalCount = allComplaints.size();
        
        // 待处理数量
        long pendingCount = allComplaints.stream()
            .filter(c -> "待处理".equals(c.getStatus()))
            .count();
        
        // 已处理数量
        long processedCount = allComplaints.stream()
            .filter(c -> "已处理".equals(c.getStatus()))
            .count();
        
        // 投诉类型分布
        Map<String, Integer> typeDistribution = new HashMap<>();
        int contentCount = 0;  // 内容举报
        int userCount = 0;     // 用户举报
        int commentCount = 0;  // 评论举报
        
        for (Complaint c : allComplaints) {
            String type = c.getType();
            if ("内容举报".equals(type)) {
                contentCount++;
            } else if ("用户举报".equals(type)) {
                userCount++;
            } else if ("评论举报".equals(type)) {
                commentCount++;
            }
        }
        
        typeDistribution.put("内容举报", contentCount);
        typeDistribution.put("用户举报", userCount);
        typeDistribution.put("评论举报", commentCount);
        
        result.put("totalCount", totalCount);
        result.put("pendingCount", pendingCount);
        result.put("processedCount", processedCount);
        result.put("typeDistribution", typeDistribution);
        
        return result;
    }

}
