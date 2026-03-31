package com.example.controller;

import com.example.common.Result;
import com.example.entity.AdaptationVersion;
import com.example.service.AdaptationVersionService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 改编版本前端操作接口
 */
@RestController
@RequestMapping("/adaptationVersion")
public class AdaptationVersionController {

    @Resource
    private AdaptationVersionService adaptationVersionService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody AdaptationVersion adaptationVersion) {
        adaptationVersionService.add(adaptationVersion);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        adaptationVersionService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody AdaptationVersion adaptationVersion) {
        adaptationVersionService.updateById(adaptationVersion);
        return Result.success();
    }

    /**
     * 根据 ID 查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        AdaptationVersion adaptationVersion = adaptationVersionService.selectById(id);
        return Result.success(adaptationVersion);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(AdaptationVersion adaptationVersion) {
        List<AdaptationVersion> list = adaptationVersionService.selectAll(adaptationVersion);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(AdaptationVersion adaptationVersion,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<AdaptationVersion> page = adaptationVersionService.selectPage(adaptationVersion, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据乐谱 ID 查询所有版本（递归查询）
     */
    @GetMapping("/selectByGoodsId/{goodsId}")
    public Result selectByGoodsId(@PathVariable Integer goodsId) {
        List<AdaptationVersion> list = adaptationVersionService.selectByGoodsId(goodsId);
        return Result.success(list);
    }

    /**
     * 构建版本树（递归查询并组装树形结构）
     */
    @GetMapping("/buildVersionTree/{goodsId}")
    public Result buildVersionTree(@PathVariable Integer goodsId) {
        List<AdaptationVersion> list = adaptationVersionService.buildVersionTree(goodsId);
        return Result.success(list);
    }

    /**
     * 根据父 ID 查询子版本
     */
    @GetMapping("/selectByParentId/{parentId}")
    public Result selectByParentId(@PathVariable Integer parentId) {
        List<AdaptationVersion> list = adaptationVersionService.selectByParentId(parentId);
        return Result.success(list);
    }

    /**
     * 审核通过
     */
    @PostMapping("/approve/{id}")
    public Result approve(@PathVariable Integer id,
                          @RequestParam Integer reviewerId,
                          @RequestParam String reviewerName,
                          @RequestParam(required = false) String adminComment) {
        adaptationVersionService.approve(id, reviewerId, reviewerName, adminComment);
        return Result.success();
    }

    /**
     * 审核拒绝
     */
    @PostMapping("/reject/{id}")
    public Result reject(@PathVariable Integer id,
                         @RequestParam Integer reviewerId,
                         @RequestParam String reviewerName,
                         @RequestParam(required = false) String adminComment) {
        adaptationVersionService.reject(id, reviewerId, reviewerName, adminComment);
        return Result.success();
    }
}
