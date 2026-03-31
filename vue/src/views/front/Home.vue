<template>
  <div class="app-container">
    <!-- 主内容区 -->
    <el-main class="main-container">
      <!-- 轮播图和为您推荐的并排布局 -->
      <div class="carousel-and-recommend-container">
        <!-- 公告栏 -->
        <el-card class="notice-section-beside-carousel">
          <h3 class="sidebar-title">公告栏</h3>
          <div class="notice-list-beside-carousel">
            <div class="notice-marquee-container">
              <div class="notice-marquee-content" :style="{ animationDuration: data.noticeList.length * 5 + 's' }">
                <div class="notice-item" v-for="(notice, index) in data.noticeList" :key="index">
                  <div class="notice-header">
                    <div class="notice-title">{{ notice.title }}</div>
                    <div class="notice-content" :title="notice.content">{{ notice.content }}</div>
                  </div>
                  <div class="notice-date">{{ formatDate(notice.createTime) }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
        <!-- 轮播图（变窄） -->
        <el-carousel
            height="260px"
            class="carousel-container carousel-narrow"
            indicator-position="outside"
            autoplay
            :interval="5000"
        >
          <el-carousel-item v-for="(item, index) in data.carouseList" :key="item.id">
            <img
                :src="item.img"
                alt="轮播图"
                class="carousel-img"
                @click="router.push('/front/goodsDetail?id=' + item.goodsId)"
                style="width: 100%; height: 100%; object-fit: cover; cursor: pointer;"
            >
          </el-carousel-item>
        </el-carousel>

        <!-- 为您推荐（放在轮播图右边） -->
        <el-card class="recommend-section-beside-carousel">
          <h3 class="sidebar-title">为您推荐</h3>
          <div class="recommend-list-beside-carousel">
            <div class="recommend-marquee-container">
              <div class="recommend-marquee-content" :style="{ animationDuration: data.recommendGoods.length * 3 + 's' }">
                <div class="recommend-item" v-for="(item, index) in data.recommendGoods" :key="index">
                  <div class="recommend-info">
                    <p class="recommend-name" @click="router.push('/front/goodsDetail?id=' + item.id)">{{ item.name }}</p>
                    <p class="recommend-meta">下载量 {{ item.saleCount }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>

      </div>

      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <div class="filter-group">
          <el-select v-model="data.selectedCategory" placeholder="选择分类" class="filter-select">
            <el-option label="全部" value=""></el-option>
            <el-option
                v-for="category in data.categoryList"
                :key="category.id"
                :label="category.name"
                :value="category.id">
            </el-option>
          </el-select>
          <el-select v-model="data.selectedDifficulty" placeholder="乐谱难度" class="filter-select">
            <el-option label="全部" value=""></el-option>
            <el-option label="简单" value="简单"></el-option>
            <el-option label="中等" value="中等"></el-option>
            <el-option label="困难" value="困难"></el-option>
          </el-select>

          <el-button type="primary" @click="filterGoods">筛选</el-button>
          <el-button type="text" @click="resetFilter">重置</el-button>
        </div>
      </div>

      <!-- 核心布局 -->
      <div class="content-wrapper">
        <!-- 主列表区 -->
        <div class="goods-list-container">
          <!-- 乐谱列表项 -->
          <el-card
              class="goods-list-item"
              v-for="(goods, index) in data.goodsList"
              :key="index"
              @click="router.push('/front/goodsDetail?id=' + goods.id)"
              style="cursor: pointer;"
          >
            <div class="goods-list-content">
              <!-- 左侧预览图 -->
              <div class="goods-preview">
                <el-image
                    :src="goods.img"
                    alt="乐谱图片"
                    class="preview-img"
                    @click.stop
                ></el-image>
              </div>

              <!-- 中间核心信息区 -->
              <div class="goods-main-info">
                <h3 class="goods-title">
                  <a @click="viewDetail(goods.id)" class="goods-name">{{ goods.name }}</a>
                  <!-- 难度标签 -->
                  <el-tag 
                    v-if="goods.difficulty" 
                    :type="getDifficultyType(goods.difficulty)"
                    size="small"
                    style="margin-left: 10px;"
                  >
                    {{ goods.difficulty }}
                  </el-tag>
                </h3>

                <div class="goods-stats">
                  <p class="goods-publisher" v-if="goods.userName">发布人：{{ goods.userName }}</p>
                  <div class="goods-counts">
                    <span class="count-item">
                      <el-icon><Star /></el-icon>
                      收藏：{{ goods.collectCount || 0 }}
                    </span>
                    <span class="count-item">
                      <el-icon><ChatDotRound /></el-icon>
                      评论：{{ goods.commentCount || 0 }}
                    </span>
                    <span class="count-item">
                      <el-icon><Download /></el-icon>
                      下载：{{ goods.saleCount }}
                    </span>
                  </div>
                </div>
                

              </div>

              <!-- 右侧操作区 -->
              <div class="goods-action-area">
                <div class="action-buttons">
                  <el-button v-if="goods.status === '上架'" type="success" icon="Download" @click.stop="buyNow(goods.id)" size="large" class="download-btn">立即下载</el-button>
                  <el-button v-else type="info" icon="el-icon-download" @click.stop="downloadFree(goods.id)" size="small">下架</el-button>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 分页控件 -->
          <div class="pagination-container">
            <el-pagination background layout="total,prev, pager, next" v-model:page-size="data.pageSize"
                           @current-change="handleCurrentChange" v-model:current-page="data.currentPage" :total="data.totalCount"/>
          </div>
        </div>

        <!-- 侧边栏 -->
        <div class="sidebar-container" style="width: 350px;">
          <!-- 热销乐谱排行 -->
          <el-card class="sidebar-card">
            <h3 class="sidebar-title">热门乐谱 TOP5</h3>
            <div class="hot-rank-list">
              <div class="rank-item" v-for="(item, index) in data.hotRankList" :key="index">
                <div class="rank-num" :class="{'top3': index < 3}">{{ index + 1 }}</div>
                <div class="rank-info">
                  <p class="rank-name" @click="router.push('/front/goodsDetail?id=' + item.id)">{{ item.name }}</p>
                  <p class="rank-meta">收藏：{{ item.collectCount || 0 }} | {{ getCategoryName(item.categoryId) }}</p>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 最新发布 -->
          <el-card class="sidebar-card">
            <h3 class="sidebar-title">最新发布 TOP5</h3>
            <div class="newest-list">
              <div class="newest-item" v-for="(item, index) in data.newestGoodsList" :key="index">
                <div class="newest-num">{{ index + 1 }}</div>
                <div class="newest-info">
                  <p class="newest-name" @click="router.push('/front/goodsDetail?id=' + item.id)">{{ item.name }}</p>
                  <p class="newest-meta">上架：{{ formatDate(item.createTime) }} | {{ getCategoryName(item.categoryId) }}</p>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import {reactive, onMounted} from "vue";
import request from "@/utils/request";
import router from "@/router";

const data = reactive({
  carouseList: [],
  goodsList: [],
  hotRankList: [],
  newestGoodsList: [],
  recommendGoods: [],
  noticeList: [], // 添加公告数据
  categoryList: [],
  categoryMap: {},
  selectedCategory: "",
  selectedDifficulty: "",
  currentPage: 1,
  pageSize: 6,
  totalCount: 0
})

// 获取标签
const getTags = (goods) => {
  return [
    goods.status,
    getCategoryName(goods.categoryId) || '分类未知'
  ];
};

// 获取标签样式类
const getTagClass = (tag) => {
  if (tag === "上架") return "tag-success";
  if (tag === "下架") return "tag-warning";
  if (["简单", "中等", "困难"].includes(tag)) return "tag-category"; // 难度标签样式
  if (["数码", "服装", "食品", "家居"].includes(tag)) return "tag-category";
  return "";
};

// 获取分类名称
const getCategoryName = (categoryId) => {
  if (!categoryId) return '未分类';

  if (data.categoryMap && data.categoryMap[categoryId]) {
    return data.categoryMap[categoryId];
  }

  return '加载中...';
};

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleDateString();
};

// 加载轮播图数据
const loadCarouseList = () => {
  request.get('/carousel/selectAll').then(res => {
    if (res.code === '200') {
      data.carouseList = res.data || [];
    }
  });
};

// 加载乐谱列表
const loadGoodsList = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.currentPage,
      pageSize: data.pageSize,
      name: '',
      categoryId: data.selectedCategory || null,
      difficulty: data.selectedDifficulty || null,  // 添加难度筛选
      status: '上架',  // 明确指定只查询上架商品
      orderBy: 'sale_count',
      orderType: 'desc'
    }
  }).then(res => {
    if (res.code === '200') {
      data.goodsList = res.data.list.map(goods => {
        return {
          id: goods.id,
          name: goods.name,
          img: goods.img,
          description: goods.description || goods.name,
          saleCount: goods.saleCount,
          status: goods.status,
          categoryId: goods.categoryId,
          collectCount: goods.collectCount || 0,
          commentCount: goods.commentCount || 0,
          difficulty: goods.difficulty || '简单',  // 添加难度信息
          userName: goods.userName  // 添加发布人名称
        };
      });
      data.totalCount = res.data.total;
    }
  });
};

// 加载热销乐谱排行
const loadHotRankList = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: 1,
      pageSize: 5,
      name: '',
      categoryId: null,
      orderBy: 'collect_count',  // 按收藏数量排序
      orderType: 'desc'
    }
  }).then(res => {
    if (res.code === '200') {
      data.hotRankList = res.data.list.map(goods => {
        return {
          id: goods.id,
          name: goods.name,
          saleCount: goods.saleCount,
          categoryId: goods.categoryId,
          collectCount: goods.collectCount || 0  // 确保包含收藏数量
        };
      });
    }
  });
};

// 加载最新乐谱
const loadNewestGoodsList = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: 1,
      pageSize: 5,
      name: '',
      categoryId: null,
      status: '上架',  // 明确指定只查询上架商品
      orderBy: 'create_time',
      orderType: 'desc'
    }
  }).then(res => {
    if (res.code === '200') {
      data.newestGoodsList = res.data.list.map(goods => {
        return {
          id: goods.id,
          name: goods.name,
          createTime: goods.createTime,
          categoryId: goods.categoryId
        };
      });
    }
  });
};

// 加载推荐乐谱
const loadRecommendGoods = () => {
  request.get('/goods/selectAll', {
    params: {
      recommend: '是',  // 只获取标记为推荐的乐谱
      status: '上架'   // 只获取上架的推荐乐谱
    }
  }).then(res => {
    if (res.code === '200') {
      let recommendList = res.data.map(goods => {
        return {
          id: goods.id,
          name: goods.name,
          saleCount: goods.saleCount
        };
      });

      // 随机打乱数组顺序
      recommendList = recommendList.sort(() => Math.random() - 0.5);

      // 取前5个随机乐谱
      data.recommendGoods = recommendList.slice(0, 5);
    }
  });
};

// 加载公告信息
const loadNoticeList = async () => {
  try {
    const res = await request.get('/notice/selectAll');
    if (res.code === '200') {
      data.noticeList = res.data || [];
    }
  } catch (error) {
    console.error('获取公告失败:', error);
    // 如果接口调用失败，使用空数组
    data.noticeList = [];
  }
};

// 加载分类映射
const loadCategoryMap = async () => {
  try {
    const res = await request.get('/category/selectAll');
    if (res.code === '200') {
      data.categoryMap = {};
      res.data.forEach(category => {
        data.categoryMap[category.id] = category.name;
      });
      // 同时更新分类列表
      data.categoryList = res.data || [];
    }
  } catch (error) {
    console.error('加载分类信息失败:', error);
  }
};

// 筛选乐谱
const filterGoods = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.currentPage,
      pageSize: data.pageSize,
      name: '',
      categoryId: data.selectedCategory || null,
      difficulty: data.selectedDifficulty || null,  // 添加难度筛选
      status: '上架',  // 只查询上架商品
      orderBy: 'sale_count',
      orderType: 'desc'
    }
  }).then(res => {
    if (res.code === '200') {
      data.goodsList = res.data.list.map(goods => {
        return {
          id: goods.id,
          name: goods.name,
          img: goods.img,
          description: goods.description || goods.name,
          saleCount: goods.saleCount,
          status: goods.status,
          categoryId: goods.categoryId,
          collectCount: goods.collectCount || 0,
          commentCount: goods.commentCount || 0,
          difficulty: goods.difficulty || '简单',  // 添加难度信息
          userName: goods.userName  // 添加发布人名称
        };
      });
      data.totalCount = res.data.total;
    }
  });
};

// 重置筛选
const resetFilter = () => {
  data.selectedCategory = "";
  data.selectedDifficulty = "";
  loadGoodsList();
};

// 分页变化
const handleCurrentChange = (val) => {
  data.currentPage = val;
  loadGoodsList();
};

// 立即购买 (直接下载乐谱)
const buyNow = (goodsId) => {
  // 检查是否登录
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');
  if (!user || !user.id) {
    ElMessage.error('请先登录');
    router.push('/login');
    return;
  }
  
  // 直接获取乐谱信息并下载文档
  request.get('/goods/selectById/' + goodsId).then(res => {
    if (res.code === '200') {
      const goods = res.data;
      if (goods.document) {
        // 下载乐谱关联的文档
        window.open(goods.document, '_blank');
        // 更新下载次数
        updateDownloadCount(goodsId);
      } else {
        ElMessage.warning('该乐谱暂无文档可下载');
      }
    } else {
      ElMessage.error(res.msg);
    }
  });
};

import {ElMessage} from "element-plus";

// 免费下载
const downloadFree = (goodsId) => {
  // 直接获取乐谱信息并下载文档
  request.get('/goods/selectById/' + goodsId).then(res => {
    if (res.code === '200') {
      const goods = res.data;
      if (goods.document) {
        // 下载乐谱关联的文档
        window.open(goods.document, '_blank');
        // 更新下载次数
        updateDownloadCount(goodsId);
      } else {
        ElMessage.warning('该乐谱暂无文档可下载');
      }
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 更新下载次数
const updateDownloadCount = (goodsId) => {
  request.get('/goods/selectById/' + goodsId).then(res => {
    if (res.code === '200') {
      const goods = res.data;
      request.put('/goods/update', { id: goodsId, saleCount: goods.saleCount + 1 }).then(updateRes => {
        if (updateRes.code === '200') {
          // 成功更新下载次数
          ElMessage.success('下载成功');
        }
      });
    }
  });
};

// 跳转到分类页面
const goToCategory = (categoryId) => {
  console.log('跳转到分类:', categoryId);
};

// 查看详情
const viewDetail = (goodsId) => {
  router.push('/front/goodsDetail?id=' + goodsId);
};

// 获取难度标签类型
const getDifficultyType = (difficulty) => {
  if (difficulty === '简单') {
    return 'success'; // 绿色
  } else if (difficulty === '中等') {
    return 'warning'; // 黄色
  } else if (difficulty === '困难') {
    return 'danger';  // 红色
  }
  return 'info'; // 默认灰色
};

onMounted(() => {
  loadCategoryMap();
  loadCarouseList();
  loadGoodsList();
  loadHotRankList();
  loadNewestGoodsList();
  loadRecommendGoods();
  loadNoticeList(); // 加载公告数据
});
</script>

<style scoped lang="scss">
// 全局样式
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

// 主内容区样式
.main-container {
  flex: 1;
  width: 1200px;
  margin: 0 auto;
  padding: 20px 0;

  // 轮播图和推荐模块的并排容器
  .carousel-and-recommend-container {
    display: flex;
    gap: 20px;
    margin-bottom: 20px;
  }

  // 调整轮播图宽度，变窄
  .carousel-narrow {
    flex: 1;  // 占据可用空间
    max-width: 70%;  // 限制最大宽度为70%
    height: 260px !important;
    
    .carousel-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  // 轮播图旁为您推荐样式
  .recommend-section-beside-carousel {
    flex: 1;
    min-width: 30%;  // 最小宽度为30%
    max-width: 30%;  // 限制最大宽度为30%
    height: 260px;
    
    .sidebar-title {
      font-size: 15px;
      font-weight: 600;
      padding: 10px 14px;
      border-bottom: 1px solid #e8e8e8;
      margin: 0;
    }
    
    .recommend-list-beside-carousel {
      padding: 10px 14px;
      height: calc(100% - 50px);  // 减去标题高度
      overflow: hidden;  // 隐藏超出部分以实现滚动效果
      
      .recommend-marquee-container {
        height: 100%;
        overflow: hidden;
        position: relative;
        
        .recommend-marquee-content {
          display: flex;
          flex-direction: column;
          height: max-content;
          animation: vertical-scroll-recommend 15s linear infinite;
          
          &:hover {
            animation-play-state: paused;
          }
        }
        
        .recommend-item {
          display: flex;
          flex-direction: column;
          align-items: flex-start;
          padding: 8px 0;
          border-bottom: 1px solid #f5f5f5;
          flex-shrink: 0; /* 防止项目被压缩 */
          
          &:last-child {
            border-bottom: none;
          }
          
          .recommend-info {
            width: 100%;
            
            .recommend-name {
              font-size: 13px;
              color: #333;
              cursor: pointer;
              max-width: 100%;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
              display: block;
              
              &:hover {
                color: #1890ff;
              }
            }
            
            .recommend-meta {
              font-size: 11px;
              color: #999;
              margin-top: 4px;
            }
          }
        }
      }
    }
  }
  
  // 轮播图旁公告栏样式
  .notice-section-beside-carousel {
    flex: 1;
    min-width: 30%;  // 最小宽度为30%
    max-width: 30%;  // 限制最大宽度为30%
    height: 260px;
    
    .sidebar-title {
      font-size: 15px;
      font-weight: 600;
      padding: 10px 14px;
      border-bottom: 1px solid #e8e8e8;
      margin: 0;
    }
    
    .notice-list-beside-carousel {
      padding: 10px 14px;
      height: calc(100% - 50px);  // 减去标题高度
      overflow: hidden;  // 隐藏超出部分以实现滚动效果
      
      .notice-marquee-container {
        height: 100%;
        overflow: hidden;
        position: relative;
        
        .notice-marquee-content {
          display: flex;
          flex-direction: column;
          height: max-content;
          animation: vertical-scroll 20s linear infinite;
          
          &:hover {
            animation-play-state: paused;
          }
        }
        
        .notice-item {
          padding: 10px 0;
          border-bottom: 1px solid #f5f5f5;
          flex-shrink: 0; /* 防止项目被压缩 */
          
          &:last-child {
            border-bottom: none;
          }
          
          .notice-header {
            display: flex;
            align-items: flex-start;
            gap: 10px;
            margin-bottom: 6px;
            
            .notice-title {
              font-size: 15px;
              font-weight: bold;
              color: #0ea5e9; /* 天蓝色，更醒目 */
              flex-shrink: 0;
              min-width: max-content;
              white-space: nowrap;
            }
            
            .notice-content {
              flex: 1;
              font-size: 13px;
              color: #666;
              line-height: 1.6;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              cursor: pointer;
              background-color: transparent;
              padding: 0;
              border: none;
              
              &:hover {
                color: #333;
                background-color: #f5f7fa;
                border-radius: 4px;
              }
            }
          }
          
          .notice-date {
            font-size: 11px;
            color: #999;
          }
        }
      }
    }
  }
  
  @keyframes vertical-scroll {
    0% {
      transform: translateY(0);
    }
    100% {
      transform: translateY(calc(-100% + 260px)); /* 260px 是容器高度，使内容滚动完后重新开始 */
    }
  }
    
  // 为您推荐滚动动画
  @keyframes vertical-scroll-recommend {
    0% {
      transform: translateY(0);
    }
    100% {
      transform: translateY(calc(-100% + 260px)); /* 260px 是容器高度 */
    }
  }
  
  // 筛选工具栏样式
  .filter-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding: 10px 16px;
    background-color: #fafafa;
    border-radius: 8px;

    .filter-group {
      display: flex;
      align-items: center;
      gap: 10px;
    }

    .filter-select {
      width: 110px;
    }
  }

  // 核心布局
  .content-wrapper {
    display: flex;
    gap: 20px;
  }

  // 乐谱列表容器
  .goods-list-container {
    flex: 12;  // 进一步增加主列表宽度
  }

  // 乐谱列表项样式
  .goods-list-item {
    margin-bottom: 12px;
    border-radius: 8px;
    overflow: hidden;
    transition: box-shadow 0.3s;

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    }

    .goods-list-content {
      display: flex;
      align-items: center;
      padding: 16px;
      gap: 16px;
    }

    // 预览图样式
    .goods-preview {
      width: 12%;  // 适当调整预览图宽度
      flex-shrink: 0;

      .preview-img {
        width: 100%;
        height: 80px;
        object-fit: cover;
        border-radius: 4px;
        cursor: pointer;
      }
    }

    // 核心信息区样式
    .goods-main-info {
      flex: 7;  // 增加信息区宽度
      display: flex;
      flex-direction: column;
      gap: 8px;

      .goods-title-bar {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .goods-name {
          font-size: 16px;
          font-weight: 600;
          color: #1890ff;
          margin: 0;
          max-width: 350px;  // 固定最大宽度
          white-space: nowrap;  // 不换行
          overflow: hidden;  // 超出部分隐藏
          text-overflow: ellipsis;  // 显示省略号

          &:hover {
            color: #096dd9;
          }
        }

        .goods-tags {
          display: flex;
          gap: 4px;

          // 标签颜色区分
          .tag-success {
            background-color: #67c23a !important;
            border-color: #67c23a !important;
            color: #fff !important;
          }
          
          .tag-danger {
            background-color: #f56c6c !important;
            border-color: #f56c6c !important;
            color: #fff !important;
          }
          
          .tag-warning {
            background-color: #e6a23c !important;
            border-color: #e6a23c !important;
            color: #fff !important;
          }

          // 分类标签颜色
          .tag-category {
            background-color: #409eff !important;
            border-color: #409eff !important;
            color: #fff !important;
          }
        }
      }

      .goods-desc {
        font-size: 13px;
        color: #666;
        line-height: 1.5;
        margin: 0;
      }

      .goods-meta {
        display: flex;
        gap: 15px;
        font-size: 12px;
        color: #999;

        a {
          color: #1890ff;
          cursor: pointer;

          &:hover {
            text-decoration: underline;
          }
        }
      }

      // 互动数据样式
      .goods-interaction {
        display: flex;
        gap: 20px;
        margin-top: 4px;

        .interaction-item {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 12px;
          color: #666;

          i {
            font-size: 14px;
            color: #1890ff;
          }

          span {
            &:hover {
              color: #1890ff;
            }
          }
        }
      }
    }

    // 右侧操作区样式
    .goods-action-area {
      flex: 2;  // 减少操作区宽度
      display: flex;
      justify-content: flex-end;
      gap: 8px;

      .action-buttons {
        display: flex;
        gap: 8px;
      }
    }
    
    // 立即下载按钮颜色 (蓝绿色)
    .download-btn {
      background-color: #0ea5e9 !important;
      border-color: #0ea5e9 !important;
      color: #fff !important;
      
      &:hover {
        background-color: #38bdf8 !important;
        border-color: #38bdf8 !important;
        color: #fff !important;
      }
      
      &:active {
        background-color: #0284c7 !important;
        border-color: #0284c7 !important;
      }
    }
  }

  // 分页容器样式
  .pagination-container {
    padding: 20px 0;
    text-align: center;
  }

  // 侧边栏样式
  .sidebar-container {
    flex: 0 0 250px;  // 固定侧边栏宽度，让主内容区更宽
    display: flex;
    flex-direction: column;
    gap: 14px;
  }

  // 轮播图和推荐模块的并排容器
  .carousel-and-recommend-container {
    display: flex;
    gap: 20px;
    margin-bottom: 20px;
  }

  // 调整轮播图宽度，变窄
  .carousel-narrow {
    flex: 1;  // 占据可用空间
    max-width: 70%;  // 限制最大宽度为70%
    height: 260px !important;
    
    .carousel-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  // 轮播图旁为您推荐样式
  .recommend-section-beside-carousel {
    flex: 1;
    min-width: 30%;  // 最小宽度为30%
    max-width: 30%;  // 限制最大宽度为30%
    height: 260px;
    
    .sidebar-title {
      font-size: 15px;
      font-weight: 600;
      padding: 10px 14px;
      border-bottom: 1px solid #e8e8e8;
      margin: 0;
    }
    
    .recommend-list-beside-carousel {
      padding: 10px 14px;
      height: calc(100% - 50px);  // 减去标题高度
      overflow: hidden;  // 隐藏超出部分以实现滚动效果
      
      .recommend-marquee-container {
        height: 100%;
        overflow: hidden;
        position: relative;
        
        .recommend-marquee-content {
          display: flex;
          flex-direction: column;
          height: max-content;
          animation: vertical-scroll-recommend 15s linear infinite;
          
          &:hover {
            animation-play-state: paused;
          }
        }
        
        .recommend-item {
          display: flex;
          flex-direction: column;
          align-items: flex-start;
          padding: 8px 0;
          border-bottom: 1px solid #f5f5f5;
          flex-shrink: 0; /* 防止项目被压缩 */
          
          &:last-child {
            border-bottom: none;
          }
          
          .recommend-info {
            width: 100%;
            
            .recommend-name {
              font-size: 13px;
              color: #333;
              cursor: pointer;
              max-width: 100%;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
              display: block;
              
              &:hover {
                color: #1890ff;
              }
            }
            
            .recommend-meta {
              font-size: 11px;
              color: #999;
              margin-top: 4px;
            }
          }
        }
      }
    }
  }

  .sidebar-card {
    border-radius: 8px;
    overflow: hidden;

    .sidebar-title {
      font-size: 15px;
      font-weight: 600;
      padding: 10px 14px;
      border-bottom: 1px solid #e8e8e8;
      margin: 0;
    }

    // 热销排行样式
    .hot-rank-list {
      padding: 10px 14px;

      .rank-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 6px 0;
        border-bottom: 1px solid #f5f5f5;

        &:last-child {
          border-bottom: none;
        }

        .rank-num {
          width: 22px;
          height: 22px;
          border-radius: 50%;
          background-color: #f5f5f5;
          color: #666;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 11px;
          font-weight: 600;
          min-width: 22px;
          line-height: 1;  // 改善垂直对齐
        }

        .rank-num.top3 {
          background-color: #1890ff;
          color: #fff;
        }

        .rank-info {
          flex: 1;

          .rank-name {
            font-size: 13px;
            color: #333;
            cursor: pointer;
            max-width: 280px;  // 固定最大宽度
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;

            &:hover {
              color: #1890ff;
            }
          }

          .rank-meta {
            font-size: 11px;
            color: #999;
            margin-top: 2px;
          }
        }
      }
    }

    // 最新发布样式
    .newest-list {
      padding: 10px 14px;

      .newest-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 6px 0;
        border-bottom: 1px solid #f5f5f5;

        &:last-child {
          border-bottom: none;
        }

        .newest-num {
          width: 22px;
          height: 22px;
          border-radius: 50%;
          background-color: #f5f5f5;
          color: #666;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 11px;
          font-weight: 600;
          min-width: 22px;
          line-height: 1;  // 改善垂直对齐
        }

        .newest-info {
          flex: 1;

          .newest-name {
            font-size: 13px;
            color: #333;
            cursor: pointer;
            max-width: 280px;  // 固定最大宽度
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;

            &:hover {
              color: #1890ff;
            }
          }

          .newest-meta {
            font-size: 11px;
            color: #999;
            margin-top: 2px;
          }
        }
      }
    }

    // 推荐乐谱样式
    .recommend-list {
      padding: 10px 14px;

      .recommend-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 6px 0;
        border-bottom: 1px solid #f5f5f5;

        &:last-child {
          border-bottom: none;
        }

        .recommend-info {
          flex: 1;

          .recommend-name {
            font-size: 13px;
            color: #333;
            cursor: pointer;
            white-space: nowrap;
            max-width: 280px;  // 固定最大宽度
            overflow: hidden;
            text-overflow: ellipsis;

            &:hover {
              color: #1890ff;
            }
          }

          .recommend-meta {
            font-size: 11px;
            color: #999;
            margin-top: 2px;
          }
        }
      }
    }
  }
}

// 响应式适配
@media screen and (max-width: 1200px) {
  .main-container {
    width: 95%;
  }

  .content-wrapper {
    flex-direction: column;
  }

  .sidebar-container {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    margin-top: 20px;  // 添加顶部间距，使侧边栏在主内容下方显示
  }

  .sidebar-card {
    width: calc((100% - 14px) / 2);
  }
}

@media screen and (max-width: 768px) {
  .goods-list-item .goods-list-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .goods-preview {
    width: 100% !important;
  }

  .goods-main-info {
    width: 100% !important;
  }

  .goods-action-area {
    width: 100% !important;
    justify-content: flex-start;
    margin-top: 8px;
  }

  .carousel-container {
    height: 180px !important;
  }
}

@media screen and (max-width: 480px) {
  .filter-toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .goods-interaction {
    flex-wrap: wrap;
    gap: 10px !important;
  }
}

.goods-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #666;
  margin-top: 8px;
  
  .goods-publisher {
    margin: 0;
    color: #666;
    font-size: 13px;
  }
  
  .goods-counts {
    display: flex;
    gap: 20px;
    align-items: center;
    
    .count-item {
      display: flex;
      align-items: center;
      gap: 5px;
      color: #666;
      font-size: 13px;
      white-space: nowrap;
      
      i {
        font-size: 16px;
        color: #1890ff;
      }
      
      &:hover {
        color: #1890ff;
      }
    }
  }
}
</style>