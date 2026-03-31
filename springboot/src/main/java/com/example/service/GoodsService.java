package com.example.service;

import com.example.entity.Goods;
import com.example.mapper.GoodsMapper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageHelper;
import com.example.utils.DateUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    /**
     * 新增
     */
    public void add(Goods goods) {
        goods.setViews(0);
        goods.setSaleCount(0);
        // 如果没有设置难度，默认为"简单"
        if (goods.getDifficulty() == null || goods.getDifficulty().isEmpty()) {
            goods.setDifficulty("简单");
        }
        String now = DateUtil.now(); //当前时间
        goods.setTime(now);

        goodsMapper.insert(goods);
    }

    /**
     * 删除
     */
    @Transactional
    public void deleteById(Integer id) {
        goodsMapper.deleteById(id);
        // 购物车功能已移除，无需删除购物车相关数据
    }

    /**
     * 修改
     */
    public void updateById(Goods goods) {
        // 如果没有设置难度，默认为"简单"
        if (goods.getDifficulty() == null || goods.getDifficulty().isEmpty()) {
            goods.setDifficulty("简单");
        }
        goodsMapper.updateById(goods);
        // 如果乐谱状态改变，可以在这里添加相关逻辑
        // 当前状态下不需要特殊处理
    }

    /**
     * 根据 ID 查询
     */
    public Goods selectById(Integer id) {
        if (id == null) {
            throw new RuntimeException("乐谱 ID 不能为空");
        }
        
        try {
            Goods goods = goodsMapper.selectById(id);
            
            if (goods == null) {
                throw new RuntimeException("乐谱不存在");
            }
            
            // 增加浏览量
            Integer currentViews = goods.getViews();
            if (currentViews == null) {
                currentViews = 0;
            }
            Integer newViews = currentViews + 1;
            goods.setViews(newViews);
            goodsMapper.updateById(goods);
            
            System.out.println("成功更新乐谱 " + id + " 的浏览量为：" + newViews);
        
            return goods;
        } catch (Exception e) {
            System.err.println("查询乐谱详情失败：" + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("查询乐谱详情失败：" + e.getMessage());
        }
    }

    /**
     * 查询所有（根据是否指定状态参数来决定查询行为）
     */
    public List<Goods> selectAll(Goods goodsParam) {
        // 如果参数为 null，创建一个空对象
        if (goodsParam == null) {
            goodsParam = new Goods();
        }
            
        // 创建一个查询对象
        Goods goodsQuery = new Goods();
        goodsQuery.setName(goodsParam.getName());
        goodsQuery.setCategoryId(goodsParam.getCategoryId());
        goodsQuery.setRecommend(goodsParam.getRecommend());
        goodsQuery.setDifficulty(goodsParam.getDifficulty()); // 添加难度查询条件
            
        // 根据是否指定了状态来决定查询行为
        // 如果 status 为 null 或空字符串，我们认为是后台管理查询，返回所有状态的商品
        // 如果 status 有值，则按指定状态查询
        if (goodsParam.getStatus() != null && !goodsParam.getStatus().isEmpty()) {
            goodsQuery.setStatus(goodsParam.getStatus());
        } else {
            // 不设置 status，查询所有状态的乐谱（后台管理用）
        }
            
        List<Goods> allGoods = goodsMapper.selectAll(goodsQuery);
            
        return allGoods;
    }

    /**
     * 分页查询（根据是否指定状态参数来决定查询行为）
     */
    public PageInfo<Goods> selectPage(Goods goodsParam, Integer pageNum, Integer pageSize) {
        // 如果参数为 null，创建一个空对象
        if (goodsParam == null) {
            goodsParam = new Goods();
        }
            
        PageHelper.startPage(pageNum, pageSize);
            
        // 创建一个查询对象
        Goods goodsQuery = new Goods();
        goodsQuery.setName(goodsParam.getName());
        goodsQuery.setCategoryId(goodsParam.getCategoryId());
        goodsQuery.setRecommend(goodsParam.getRecommend());
        goodsQuery.setDifficulty(goodsParam.getDifficulty()); // 添加难度查询条件
            
        // 根据是否指定了状态来决定查询行为
        // 如果 status 为 null 或空字符串，我们认为是后台管理查询，返回所有状态的商品
        // 如果 status 有值，则按指定状态查询
        if (goodsParam.getStatus() != null && !goodsParam.getStatus().isEmpty()) {
            goodsQuery.setStatus(goodsParam.getStatus());
        } else {
            // 不设置 status，查询所有状态的乐谱（后台管理用）
        }
            
        // 添加排序参数
        goodsQuery.setOrderBy(goodsParam.getOrderBy());
        goodsQuery.setOrderType(goodsParam.getOrderType());
            
        List<Goods> allGoods = goodsMapper.selectAll(goodsQuery);
            
        return PageInfo.of(allGoods);
    }

    /**
     * 根据用户ID分页查询
     */
    public PageInfo<Goods> selectPageByUserId(Goods goodsParam, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        
        // 创建一个查询对象
        Goods goodsQuery = new Goods();
        goodsQuery.setName(goodsParam.getName());
        goodsQuery.setCategoryId(goodsParam.getCategoryId());
        goodsQuery.setRecommend(goodsParam.getRecommend());
        goodsQuery.setDifficulty(goodsParam.getDifficulty());
        goodsQuery.setUserId(goodsParam.getUserId()); // 设置用户ID
        
        // 根据是否指定了状态来决定查询行为
        if (goodsParam.getStatus() != null && !goodsParam.getStatus().isEmpty()) {
            goodsQuery.setStatus(goodsParam.getStatus());
        } else {
            // 不设置status，查询所有状态的乐谱
        }
        
        // 添加排序参数
        goodsQuery.setOrderBy(goodsParam.getOrderBy());
        goodsQuery.setOrderType(goodsParam.getOrderType());
        
        List<Goods> userGoods = goodsMapper.selectByUserId(goodsQuery);
        
        return PageInfo.of(userGoods);
    }

    /**
     * 更新乐谱状态为上架/下架模式
     */
    public void updateStatusToOnOffShelf() {
        List<Goods> allGoods = goodsMapper.selectAll(new Goods());
        for (Goods goods : allGoods) {
            goodsMapper.updateById(goods);
        }
    }
}