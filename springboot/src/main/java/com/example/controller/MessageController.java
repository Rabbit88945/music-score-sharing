package com.example.controller;

import com.example.common.Result;
import com.example.entity.Message;
import com.example.service.MessageService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端操作接口
 **/
@RestController
@RequestMapping("/message")
public class MessageController {

    @Resource
    private MessageService messageService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Message message) {
        messageService.add(message);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        messageService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Message message) {
        messageService.updateById(message);
        return Result.success();
    }

    /**
     * 标记为已读
     */
    @PutMapping("/markRead/{id}")
    public Result markAsRead(@PathVariable Integer id) {
        messageService.markAsRead(id);
        return Result.success();
    }

    /**
     * 批量标记为已读
     */
    @PutMapping("/markReadBatch/{userId}")
    public Result markAsReadBatch(@PathVariable Integer userId) {
        messageService.markAsReadBatch(userId);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Message message = messageService.selectById(id);
        return Result.success(message);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Message message) {
        List<Message> list = messageService.selectAll(message);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Message message,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Message> page = messageService.selectPage(message, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取聊天列表（去重后的用户列表，每个用户显示最新一条消息）
     */
    @GetMapping("/chatList")
    public Result getChatList(@RequestParam Integer userId) {
        List<Message> list = messageService.getChatList(userId);
        return Result.success(list);
    }

}
