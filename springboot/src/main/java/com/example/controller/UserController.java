package com.example.controller;

import com.example.common.Result;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.service.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

//第一步先写@RestController 表示返回JSON
@RestController
//接口统一的前缀
@RequestMapping("/user")
public class UserController {
    //连接service
    @Resource
    private UserService userService;

    @GetMapping("/selectPage")
    /*
    * 通用的返回对象 Result 在common文件中
    *分页查询 @RequestParam接收前端的url参数
    *接口请求方式：http://localhost:9090/user/selectPage?pageNum=1&pageSize=10
     */
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,//当前页码
                             @RequestParam(defaultValue = "10") Integer pageSize,//没页展示的数据数
                             @RequestParam(required = false) String name){
        PageInfo<User> PageInfo = userService.selectPage(pageNum, pageSize,name);
        return Result.success(PageInfo);
    }

    /**
     * 删除数据
     * PathVariable可以解析路径里面的参数作为接口的参数
     * 接口路径：/user/delete/1
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){
        userService.deleteById(id);
        return Result.success();
    }

    /**
     * 新增数据
     * user 参数对象
     * 返回状态Result
     */
    @PostMapping("/add")
    public Result add(@RequestBody User user){
        userService.add(user);
        return Result.success();
    }

    /**
     * 编辑数据
     * user 参数对象
     * 返回状态Result
     */
    @PutMapping("/update")
    public Result update(@RequestBody User user){
        userService.update(user);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        User user = userService.selectById(id);
        return Result.success(user);
    }

//报错405就是调用的方法跟实际的方法不一致，比如后端是post，前端是put
}

