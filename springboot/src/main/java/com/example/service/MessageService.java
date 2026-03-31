package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Message;
import com.example.mapper.MessageMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务处理
 **/
@Service
public class MessageService {

    @Resource
    private MessageMapper messageMapper;

    /**
     * 新增
     */
    public void add(Message message) {
        message.setTime(DateUtil.now());
        message.setIsRead(0);
        messageMapper.insert(message);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        messageMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Message message) {
        messageMapper.updateById(message);
    }

    /**
     * 标记为已读
     */
    public void markAsRead(Integer id) {
        Message message = new Message();
        message.setId(id);
        message.setIsRead(1);
        messageMapper.updateById(message);
    }

    /**
     * 批量标记为已读
     */
    public void markAsReadBatch(Integer userId) {
        messageMapper.updateReadByToId(userId);
    }

    /**
     * 根据ID查询
     */
    public Message selectById(Integer id) {
        return messageMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Message> selectAll(Message message) {
        return messageMapper.selectAll(message);
    }

    /**
     * 分页查询
     */
    public PageInfo<Message> selectPage(Message message, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Message> list = messageMapper.selectAll(message);
        return PageInfo.of(list);
    }

    /**
     * 获取聊天列表（去重后的用户列表，每个用户显示最新一条消息）
     */
    public List<Message> getChatList(Integer userId) {
        return messageMapper.selectChatList(userId);
    }

}
