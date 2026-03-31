package com.example.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.unit.DataUnit;
import com.example.common.Result;
import com.example.entity.*;
import com.example.service.*;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;


@RestController
public class WebController {

    @Resource
    private AdminService adminService;
    @Resource
    private UserService userService;
    @Resource
    GoodsService goodsService;
    @Resource
    CategoryService categoryService;
    @Resource
    private CollectService collectService;
    @Resource
    private CommentService commentService;

    /**
     * 默认请求接口
     */
    @GetMapping("/")
    public Result hello() {
        return Result.success();
    }


    /**
     * 登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account, jakarta.servlet.http.HttpSession session) {
        Account ac = null;
        if ("管理员".equals(account.getRole())) {
            ac = adminService.login(account);
        }
        if ("普通用户".equals(account.getRole())) {
            ac = userService.login(account);
        }
        if (ac == null) {
            return Result.error("登录失败，用户不存在");
        }
        
        // 将用户ID存储到session中，供后续接口使用
        if (ac instanceof User) {
            session.setAttribute("user_id", ((User) ac).getId());
            session.setAttribute("user_role", "普通用户");
        } else if (ac instanceof Admin) {
            session.setAttribute("user_id", ((Admin) ac).getId());
            session.setAttribute("user_role", "管理员");
        }
        
        return Result.success(ac);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (!user.getPassword().equals(user.getNewPassword())) {
            return Result.error("两次输入密码不一致");
        }
        userService.add(user);
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if ("管理员".equals(account.getRole())) {
            adminService.updatePassword(account);
        }
        if ("普通用户".equals(account.getRole())) {
            userService.updatePassword(account);
        }
        return Result.success();
    }


    // 后台数据统计 - 核心指标概览
    @GetMapping("/count")
    public Result count() {
        // 乐谱相关统计
        List<Goods> allGoods = goodsService.selectAll(null);
        Integer totalGoods = allGoods.size();
        
        // 计算总下载量、总收藏数、总评论数
        Integer totalDownloads = allGoods.stream().mapToInt(g -> g.getSaleCount() != null ? g.getSaleCount() : 0).sum();
        Integer totalCollects = allGoods.stream().mapToInt(g -> g.getCollectCount() != null ? g.getCollectCount() : 0).sum();
        Integer totalComments = allGoods.stream().mapToInt(g -> g.getCommentCount() != null ? g.getCommentCount() : 0).sum();
        
        // 用户统计
        Integer totalUsers = userService.selectByAll(null).size();
        
        // 收藏总数和评论总数
        Integer totalCollectCount = collectService.selectAll(null).size();
        Integer totalCommentCount = commentService.selectAll(null).size();
        
        Map<String, Object> map = new HashMap<>();
        map.put("totalGoods", totalGoods);           // 乐谱总数
        map.put("totalUsers", totalUsers);           // 用户总数
        map.put("totalDownloads", totalDownloads);   // 总下载量
        map.put("totalCollects", totalCollectCount); // 总收藏数
        map.put("totalComments", totalCommentCount); // 总评论数
        
        return Result.success(map);
    }

    @GetMapping("/selectLine")
    public Result selectLine() {
        Date date = new Date();
        DateTime start = DateUtil.offsetDay(date, -6);
        List<DateTime> dateTimes = DateUtil.rangeToList(start, date, DateField.DAY_OF_YEAR);
        List<String> dateStrList = dateTimes.stream().map(dateTime -> DateUtil.format(dateTime, "MM-dd")).sorted().toList();
        
        // 统计近 7 天每天的新增乐谱数
        ArrayList<Integer> goodsCountList = new ArrayList<>();
        // 统计近 7 天每天的新增用户数
        ArrayList<Integer> userCountList = new ArrayList<>();
        
        List<Goods> allGoods = goodsService.selectAll(null);
        List<User> allUsers = userService.selectByAll(null);
        
        for (String day : dateStrList) {
            // 统计这一天新增的乐谱数量
            int dayGoods = 0;
            for (Goods goods : allGoods) {
                if (goods.getTime() != null && goods.getTime().contains(day)) {
                    dayGoods++;
                }
            }
            goodsCountList.add(dayGoods);
            
            // 统计这一天新增的用户数量（这里简化处理，实际应该用创建时间字段）
            userCountList.add(0); // 暂时返回 0，需要用户表有创建时间字段
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("date", dateStrList);
        map.put("goodsCount", goodsCountList);  // 乐谱新增趋势
        map.put("userCount", userCountList);    // 用户新增趋势
        return Result.success(map);
    }

    @GetMapping("/selectPie")
    public Result selectPie() {
        List<Map<String, Object>> list = new ArrayList<>();
        List<Category> categories = categoryService.selectAll(null);
        List<Goods> allGoods = goodsService.selectAll(null);
        
        for (Category category : categories) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", category.getName());
            
            // 统计该分类下的乐谱数量
            long count = allGoods.stream()
                .filter(g -> g.getCategoryId() != null && g.getCategoryId().equals(category.getId()))
                .count();
            
            map.put("value", count);
            
            // 只显示有乐谱的分类
            if (count > 0) {
                list.add(map);
            }
        }
        return Result.success(list);
    }
    
    /**
     * 获取活跃创作者排行榜
     * @param type 排序类型：count-上传数量，popularity-总人气
     * @param limit 返回数量
     */
    @GetMapping("/user/creatorRank")
    public Result getCreatorRank(@RequestParam(defaultValue = "popularity") String type,
                                 @RequestParam(defaultValue = "10") Integer limit) {
        List<Goods> allGoods = goodsService.selectAll(null);
        
        // 按用户分组统计
        Map<Integer, List<Goods>> userGoodsMap = allGoods.stream()
            .filter(g -> g.getUserId() != null)
            .collect(java.util.stream.Collectors.groupingBy(Goods::getUserId));
        
        List<Map<String, Object>> resultList = new ArrayList<>();
        
        for (Map.Entry<Integer, List<Goods>> entry : userGoodsMap.entrySet()) {
            Integer userId = entry.getKey();
            List<Goods> userGoods = entry.getValue();
            
            Map<String, Object> map = new HashMap<>();
            map.put("userId", userId);
            map.put("userName", userGoods.get(0).getUserName());
            map.put("goodsCount", userGoods.size());
            
            // 统计总下载量、总收藏数、总评论数
            int totalDownloads = userGoods.stream()
                .mapToInt(g -> g.getSaleCount() != null ? g.getSaleCount() : 0)
                .sum();
            int totalCollects = userGoods.stream()
                .mapToInt(g -> g.getCollectCount() != null ? g.getCollectCount() : 0)
                .sum();
            int totalComments = userGoods.stream()
                .mapToInt(g -> g.getCommentCount() != null ? g.getCommentCount() : 0)
                .sum();
            
            map.put("totalDownloads", totalDownloads);
            map.put("totalCollects", totalCollects);
            map.put("totalComments", totalComments);
            
            // 计算总人气（总下载 + 总收藏 + 总评论）
            int totalPopularity = totalDownloads + totalCollects + totalComments;
            map.put("totalPopularity", totalPopularity);
            
            resultList.add(map);
        }
        
        // 排序
        if ("count".equals(type)) {
            resultList.sort((a, b) -> Integer.compare((Integer)b.get("goodsCount"), (Integer)a.get("goodsCount")));
        } else if ("downloads".equals(type)) {
            resultList.sort((a, b) -> Integer.compare((Integer)b.get("totalDownloads"), (Integer)a.get("totalDownloads")));
        } else if ("collects".equals(type)) {
            resultList.sort((a, b) -> Integer.compare((Integer)b.get("totalCollects"), (Integer)a.get("totalCollects")));
        } else if ("comments".equals(type)) {
            resultList.sort((a, b) -> Integer.compare((Integer)b.get("totalComments"), (Integer)a.get("totalComments")));
        } else if ("popularity".equals(type)) {
            resultList.sort((a, b) -> Integer.compare((Integer)b.get("totalPopularity"), (Integer)a.get("totalPopularity")));
        }
        
        // 返回指定数量的结果
        List<Map<String, Object>> result = resultList.stream().limit(limit).toList();
        return Result.success(result);
    }
    
    /**
     * 获取评论统计信息
     */
    @GetMapping("/comment/statistics")
    public Result getCommentStatistics() {
        List<Comment> allComments = commentService.selectAll(null);
        
        // 统计评分分布
        Map<Integer, Long> scoreDistribution = new HashMap<>();
        double totalScore = 0;
        int validScoreCount = 0;
        
        for (Comment comment : allComments) {
            Double scoreDouble = comment.getScore();
            if (scoreDouble != null && scoreDouble >= 1 && scoreDouble <= 5) {
                Integer score = scoreDouble.intValue();
                scoreDistribution.put(score, scoreDistribution.getOrDefault(score, 0L) + 1);
                totalScore += scoreDouble;
                validScoreCount++;
            }
        }
        
        double avgScore = validScoreCount > 0 ? totalScore / validScoreCount : 0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", allComments.size());
        result.put("avgScore", Math.round(avgScore * 10) / 10.0); // 保留一位小数
        result.put("scoreDistribution", scoreDistribution);
        
        // 计算好评率（4-5 星占比）
        long goodCount = scoreDistribution.getOrDefault(4, 0L) + scoreDistribution.getOrDefault(5, 0L);
        double goodRate = validScoreCount > 0 ? (double)goodCount / validScoreCount * 100 : 0;
        result.put("goodRate", Math.round(goodRate * 10) / 10.0);
        
        return Result.success(result);
    }
}