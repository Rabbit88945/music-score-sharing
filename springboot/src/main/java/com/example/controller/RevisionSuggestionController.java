package com.example.controller;

import com.example.common.Result;
import com.example.entity.RevisionSuggestion;
import com.example.service.RevisionSuggestionService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 修订建议前端操作接口
 */
@RestController
@RequestMapping("/revisionSuggestion")
public class RevisionSuggestionController {

    @Resource
    private RevisionSuggestionService revisionSuggestionService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody RevisionSuggestion revisionSuggestion) {
        revisionSuggestionService.add(revisionSuggestion);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        revisionSuggestionService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody RevisionSuggestion revisionSuggestion) {
        revisionSuggestionService.updateById(revisionSuggestion);
        return Result.success();
    }

    /**
     * 根据 ID 查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        RevisionSuggestion revisionSuggestion = revisionSuggestionService.selectById(id);
        return Result.success(revisionSuggestion);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(RevisionSuggestion revisionSuggestion) {
        List<RevisionSuggestion> list = revisionSuggestionService.selectAll(revisionSuggestion);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(RevisionSuggestion revisionSuggestion,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<RevisionSuggestion> page = revisionSuggestionService.selectPage(revisionSuggestion, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据乐谱 ID 查询
     */
    @GetMapping("/selectByGoodsId/{goodsId}")
    public Result selectByGoodsId(@PathVariable Integer goodsId) {
        List<RevisionSuggestion> list = revisionSuggestionService.selectByGoodsId(goodsId);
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
        revisionSuggestionService.approve(id, reviewerId, reviewerName, adminComment);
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
        revisionSuggestionService.reject(id, reviewerId, reviewerName, adminComment);
        return Result.success();
    }
}
