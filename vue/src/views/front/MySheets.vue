<template>
  <div class="my-sheets-page">
    <div class="my-sheets-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">🎵 我的乐谱</h1>
      <p class="page-subtitle">管理您的音乐作品与改编版本</p>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="currentTab" class="my-tabs" @tab-click="handleTabChange">
      <el-tab-pane label="🎼 我发布的乐谱" name="published"></el-tab-pane>
      <el-tab-pane label="🎸 我改编的乐谱" name="adapted"></el-tab-pane>
    </el-tabs>

    <!-- 搜索和筛选 -->
    <div class="filter-section" v-if="currentTab === 'published'">
      <div class="search-wrapper">
        <div class="search-input-container">
          <el-icon class="search-icon"><Search /></el-icon>
          <el-input 
            v-model="searchForm.name" 
            placeholder="搜索乐谱名称..." 
            clearable
            @keyup.enter="handleSearch"
            class="modern-search-input"
          >
            <template #append>
              <el-button type="primary" class="search-btn" @click="handleSearch">
                <el-icon><Search /></el-icon>
                <span  style="color: #fff">搜索</span>
              </el-button>
            </template>
          </el-input>
        </div>
        <el-button @click="resetSearch" class="reset-btn" circle>
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 我发布的乐谱列表 -->
    <el-card class="list-card" shadow="never" v-if="currentTab === 'published'">
      <el-table 
        :data="sheetList" 
        stripe 
        style="width: 100%" 
        class="modern-table"
      >
        <el-table-column prop="name" label="乐谱名称" width="150"></el-table-column>
        <el-table-column prop="img" label="封面" width="120">
          <template #default="{ row }">
            <img :src="row.img" alt="封面" class="cover-image" />
          </template>
        </el-table-column>
        <el-table-column prop="saleCount" label="下载量" width="90" sortable>
          <template #default="{ row }">
            <div class="stat-cell">
              <el-icon><Download /></el-icon>
              <span>{{ row.saleCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="collectCount" label="收藏数" width="90" sortable>
          <template #default="{ row }">
            <div class="stat-cell">
              <el-icon><Star /></el-icon>
              <span>{{ row.collectCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="commentCount" label="评论数" width="90" sortable>
          <template #default="{ row }">
            <div class="stat-cell">
              <el-icon><ChatDotRound /></el-icon>
              <span>{{ row.commentCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag 
              v-if="row.difficulty" 
              :type="getDifficultyType(row.difficulty)"
              size="small"
              effect="light"
              round
            >
              {{ row.difficulty }}
            </el-tag>
            <span v-else class="no-difficulty">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="time" label="发布时间" width="110"></el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button 
                size="small" 
                type="primary" 
                @click="viewDetails(row)"
                plain
                round
              >
                查看
              </el-button>
              <el-button 
                size="small" 
                type="success" 
                @click="editSheet(row)"
                plain
                round
              >
                编辑
              </el-button>
              <el-button 
                size="small" 
                type="danger" 
                @click="deleteSheet(row)"
                plain
                round
                class="delete-btn"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          background
          class="modern-pagination"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 我改编的乐谱列表 -->
    <el-card class="list-card" shadow="never" v-if="currentTab === 'adapted'">
      <el-table 
        :data="adaptedSheetList" 
        stripe 
        style="width: 100%" 
        class="modern-table"
      >
        <el-table-column prop="goodsName" label="原乐谱名称" width="150"></el-table-column>
        <el-table-column prop="versionName" label="改编版本名称" width="150"></el-table-column>
        <el-table-column prop="img" label="封面" width="120">
          <template #default="{ row }">
            <img :src="row.img || row.goodsImg" alt="封面" class="cover-image" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getAdaptationStatusType(row.status)" 
              effect="light"
              round
            >
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="改编代数" width="100">
          <template #default="{ row }">
            <span v-if="row.level === 0">原版</span>
            <span v-else>第 {{ row.level + 1 }} 代</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="160"></el-table-column>
        <el-table-column prop="adminComment" label="审核意见" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.adminComment && row.status !== '待审核'">{{ row.adminComment }}</span>
            <span v-else style="color: #999">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button 
                size="small" 
                type="primary" 
                @click="viewAdaptationDetail(row)"
                plain
                round
              >
                详情
              </el-button>
              <el-button 
                size="small" 
                v-if="row.document"
                type="success" 
                @click="downloadAdaptationDocument(row)"
                plain
                round
              >
                下载
              </el-button>
              <el-button 
                size="small" 
                type="danger" 
                @click="deleteAdaptation(row)"
                plain
                round
                class="delete-btn"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          @size-change="handleAdaptedSizeChange"
          @current-change="handleAdaptedCurrentChange"
          :current-page="adaptedCurrentPage"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="adaptedPageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="adaptedTotal"
          background
          class="modern-pagination"
        >
        </el-pagination>
      </div>
    </el-card>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import { Search, Refresh, Download, Star, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'MySheets',
  components: {
    Search,
    Refresh,
    Download,
    Star,
    ChatDotRound
  },
  data() {
    return {
      sheetList: [],
      searchForm: {
        name: ''
      },
      currentPage: 1,
      pageSize: 10,
      total: 0,
      // 我改编的乐谱相关
      currentTab: 'published',
      adaptedSheetList: [],
      adaptedCurrentPage: 1,
      adaptedPageSize: 10,
      adaptedTotal: 0
    }
  },
  created() {
    this.loadMySheets()
  },
  methods: {
    // 切换 Tab
    async handleTabChange() {
      // 使用 nextTick 确保 DOM 更新后再加载数据
      await this.$nextTick();
      
      if (this.currentTab === 'published') {
        this.loadMySheets()
      } else {
        this.loadAdaptedSheets()
      }
    },
    async loadMySheets() {
      try {
        // 从 localStorage 获取当前登录用户信息
        const user = JSON.parse(localStorage.getItem('system-user') || '{}')
        console.log('=== 当前登录用户 ===', user)
        
        if (!user || !user.id) {
          this.$message.error('请先登录')
          this.$router.push('/login')
          return
        }
        
        const res = await request.get('/goods/my', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            name: this.searchForm.name,
            userId: user.id  // 显式传递 userId 作为双保险
          }
        })
        
        console.log('=== 请求参数 ===', {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          name: this.searchForm.name,
          userId: user.id
        })
        console.log('=== 后端返回的数据 ===', res)
        
        // 检查响应状态码
        if (res.code !== '200') {
          this.$message.error(res.msg || '加载失败')
          console.error('后端返回错误:', res.msg)
          return
        }
        
        // 检查 data 是否存在
        if (!res.data) {
          console.warn('后端返回的 data 为空，可能是 session 中 user_id 丢失')
          this.sheetList = []
          this.total = 0
          this.$message.warning('未查询到您的乐谱数据')
          return
        }
        
        // 安全地获取 list 和 total
        this.sheetList = res.data.list || []
        this.total = res.data.total || 0
        
        console.log('=== 加载我的乐谱成功 ===', {
          sheetCount: this.sheetList.length,
          total: this.total,
          sheets: this.sheetList
        })
      } catch (error) {
        console.error('=== 加载我的乐谱异常 ===', error)
        this.$message.error('加载失败，请刷新重试')
      }
    },
    handleSearch() {
      this.currentPage = 1
      this.loadMySheets()
    },
    resetSearch() {
      this.searchForm = {
        name: ''
      }
      this.currentPage = 1
      this.loadMySheets()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.loadMySheets()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadMySheets()
    },
    // 加载我改编的乐谱
    async loadAdaptedSheets() {
      try {
        const user = JSON.parse(localStorage.getItem('system-user') || '{}')
        console.log('=== 当前登录用户（改编） ===', user)
        
        if (!user || !user.id) {
          this.$message.error('请先登录')
          this.$router.push('/login')
          return
        }
        
        const res = await request.get('/adaptationVersion/selectPage', {
          params: {
            pageNum: this.adaptedCurrentPage,
            pageSize: this.adaptedPageSize,
            userId: user.id
          }
        })
        
        console.log('=== 请求参数（改编） ===', {
          pageNum: this.adaptedCurrentPage,
          pageSize: this.adaptedPageSize,
          userId: user.id
        })
        console.log('=== 后端返回的数据（改编） ===', res)
        
        if (res.code === '200') {
          this.adaptedSheetList = res.data?.list || []
          this.adaptedTotal = res.data?.total || 0
          console.log('=== 改编乐谱列表 ===', this.adaptedSheetList)
        } else {
          this.$message.error(res.msg || '加载失败')
        }
      } catch (error) {
        console.error('加载改编乐谱异常:', error)
        this.$message.error('加载失败，请刷新重试')
      }
    },
    handleAdaptedSizeChange(val) {
      this.adaptedPageSize = val
      this.loadAdaptedSheets()
    },
    handleAdaptedCurrentChange(val) {
      this.adaptedCurrentPage = val
      this.loadAdaptedSheets()
    },
    // 查看改编版本详情
    viewAdaptationDetail(row) {
      ElMessageBox.alert(
        `<div style="text-align: left;">
          <h3>${row.versionName}</h3>
          <p><strong>原乐谱：</strong>${row.goodsName}</p>
          <p><strong>创作时间：</strong>${this.formatTime(row.createTime)}</p>
          <p><strong>审核状态：</strong>${row.status}</p>
          <p><strong>改编代数：</strong>${row.level === 0 ? '原版' : `第 ${row.level + 1} 代`}</p>
          <p><strong>版本描述：</strong></p>
          <p>${row.description || '无'}</p>
          <p><strong>改编内容：</strong></p>
          <div style="white-space: pre-wrap;">${row.content || '无'}</div>
          ${row.adminComment ? `<div style="margin-top: 10px; padding: 10px; background-color: ${row.status === '已通过' ? '#e8f5e9' : '#ffebee'}; border-radius: 4px;"><strong>审核意见：</strong> ${row.adminComment}</div>` : ''}
        </div>`,
        '改编版本详情',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '关闭'
        }
      ).catch(() => {});
    },
    // 下载改编版本文档
    downloadAdaptationDocument(row) {
      if (row.document) {
        window.open(row.document, '_blank');
      } else {
        ElMessage.warning('该版本暂无文档');
      }
    },
    // 删除改编版本
    async deleteAdaptation(row) {
      try {
        await ElMessageBox.confirm(
          `确定删除改编版本 "${row.versionName}" 吗？\n删除后无法恢复!`,
          '警告',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning',
            confirmButtonClass: 'el-button--danger'
          }
        );

        // 显示加载提示
        const loadingMsg = ElMessage({
          message: '正在删除...',
          type: 'info',
          duration: 0
        });

        try {
          await request.delete(`/adaptationVersion/delete/${row.id}`);
          
          // 关闭加载提示
          loadingMsg.close();
          
          // 显示成功提示
          ElMessage.success('删除成功');
          
          // 重新加载列表
          await this.loadAdaptedSheets();
        } catch (deleteError) {
          // 关闭加载提示
          loadingMsg.close();
          
          // 显示错误信息
          console.error('删除请求失败:', deleteError);
          const errorMsg = deleteError.response?.data?.msg || deleteError.message || '删除失败';
          ElMessage.error(errorMsg);
        }
      } catch (error) {
        // 用户取消删除或确认框被取消
        if (error !== 'cancel' && !error.toString().includes('cancel')) {
          console.error('删除操作异常:', error);
        }
      }
    },
    getDifficultyType(difficulty) {
      if (difficulty === '简单') {
        return 'success'; // 绿色
      } else if (difficulty === '中等') {
        return 'warning'; // 黄色
      } else if (difficulty === '困难') {
        return 'danger';  // 红色
      }
      return 'info'; // 默认灰色
    },
    // 获取改编版本状态类型
    getAdaptationStatusType(status) {
      if (status === '已通过') return 'success';
      if (status === '已拒绝') return 'danger';
      return 'warning';
    },
    // 格式化时间
    formatTime(time) {
      if (!time) return '';
      const date = new Date(time);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    viewDetails(row) {
      this.$router.push({ path: '/front/goodsDetail', query: { id: row.id }})
    },
    editSheet(row) {
      this.$router.push({ path: '/front/uploadSheet', query: { id: row.id }})
    },
    async deleteSheet(row) {
      try {
        // 检查是否有收藏和评论
        if (row.collectCount > 0 || row.commentCount > 0) {
          const tips = [];
          if (row.collectCount > 0) {
            tips.push(`${row.collectCount}人收藏`);
          }
          if (row.commentCount > 0) {
            tips.push(`${row.commentCount}条评论`);
          }
          
          await ElMessageBox.confirm(
            `确定删除乐谱 "${row.name}" 吗？\n\n提示：该乐谱有${tips.join('、')},删除后无法恢复!`,
            '警告',
            {
              confirmButtonText: '确定删除',
              cancelButtonText: '取消',
              type: 'warning',
              confirmButtonClass: 'el-button--danger'
            }
          );
        } else {
          await ElMessageBox.confirm(
            `确定删除乐谱 "${row.name}" 吗？`,
            '提示',
            {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }
          );
        }

        // 显示加载提示
        const loadingMsg = ElMessage({
          message: '正在删除...',
          type: 'info',
          duration: 0
        });

        try {
          await request.delete(`/goods/delete/${row.id}`);
          
          // 关闭加载提示
          loadingMsg.close();
          
          // 显示成功提示
          ElMessage.success('删除成功');
          
          // 重新加载列表
          await this.loadMySheets();
        } catch (deleteError) {
          // 关闭加载提示
          loadingMsg.close();
          
          // 显示错误信息
          console.error('删除请求失败:', deleteError);
          const errorMsg = deleteError.response?.data?.msg || deleteError.message || '删除失败';
          ElMessage.error(errorMsg);
        }
      } catch (error) {
        // 用户取消删除或确认框被取消
        if (error !== 'cancel' && !error.toString().includes('cancel')) {
          console.error('删除操作异常:', error);
        }
      }
    }
  }
}
</script>

<style>
/* 全局样式 - 用于覆盖 Element Plus 组件样式 */
.my-sheets-page .filter-card .el-card__body {
  padding: 0;
}

.my-sheets-page .modern-search-input .el-input__wrapper {
  padding-left: 45px !important;
  border-radius: 8px !important;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05) !important;
  transition: all 0.3s ease !important;
}

.my-sheets-page .modern-search-input .el-input__wrapper:hover,
.my-sheets-page .modern-search-input .el-input__wrapper.is-focus {
  box-shadow: 0 4px 16px rgba(14, 165, 233, 0.2) !important;
}

.my-sheets-page .modern-pagination .el-pager li {
  border-radius: 6px !important;
  min-width: 32px !important;
  height: 32px !important;
  line-height: 32px !important;
  font-weight: 500 !important;
  transition: all 0.3s ease !important;
}

.my-sheets-page .modern-pagination .el-pager li:hover {
  transform: scale(1.1) !important;
}

.my-sheets-page .modern-pagination .el-pager li.is-active {
  background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%) !important;
  border-color: transparent !important;
}

.my-sheets-page .modern-pagination .el-pagination__sizes .el-input .el-input__wrapper {
  border-radius: 6px !important;
}

.my-sheets-page .modern-pagination .btn-prev,
.my-sheets-page .modern-pagination .btn-next {
  border-radius: 6px !important;
  transition: all 0.3s ease !important;
}

.my-sheets-page .modern-pagination .btn-prev:hover,
.my-sheets-page .modern-pagination .btn-next:hover {
  transform: scale(1.1) !important;
  background-color: #f5f7ff !important;
}

.my-sheets-page .modern-table .el-table__header th {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%) !important;
  color: #606266 !important;
  font-weight: 600 !important;
  font-size: 14px !important;
}

.my-sheets-page .modern-table .el-table__row:hover {
  background-color: #f5f7ff !important;
}

.my-sheets-page .modern-table .el-button--small {
  padding: 6px 14px !important;
  font-size: 13px !important;
  border-radius: 6px !important;
  transition: all 0.3s ease !important;
}

.my-sheets-page .modern-table .el-button--small:hover {
  transform: translateY(-2px) !important;
}

/* 删除按钮特殊样式 */
.my-sheets-page .modern-table .delete-btn {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

.my-sheets-page .modern-table .delete-btn:hover {
  transform: scale(1.05) !important;
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3) !important;
}

.my-sheets-page .modern-table .delete-btn:active {
  transform: scale(0.95) !important;
}
</style>

<style scoped>
.my-sheets-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 20px;
}

/* ========== 页面标题样式 ========== */
.page-header {
  text-align: center;
  margin-bottom: 30px;
  padding: 30px 20px;
  background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%);
  border-radius: 16px;
  color: white;
  box-shadow: 0 10px 30px rgba(14, 165, 233, 0.3);
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px 0;
  letter-spacing: 1px;
}

.page-subtitle {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

/* ========== 搜索框样式 ========== */
.filter-section {
  margin-bottom: 25px;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0;
}

.search-input-container {
  flex: 1;
  position: relative;
}

.search-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #909399;
  font-size: 18px;
  z-index: 1;
  pointer-events: none;
}

.modern-search-input .el-input__wrapper {
  padding-left: 45px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.modern-search-input .el-input__wrapper:hover,
.modern-search-input .el-input__wrapper.is-focus {
  box-shadow: 0 4px 16px rgba(14, 165, 233, 0.2);
}

.search-btn {
  border-radius: 0 8px 8px 0;
  padding: 12px 24px;
  font-weight: 500;
  background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%);
  border: none;
  color: white;
  transition: all 0.3s ease;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(14, 165, 233, 0.4);
  color: white;
}

.reset-btn {
  width: 40px;
  height: 40px;
  border: 2px solid #e4e7ed;
  background: white;
  color: #606266;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.reset-btn:hover {
  border-color: #0ea5e9;
  color: #0ea5e9;
  transform: rotate(90deg);
}

/* ========== 表格样式 ========== */

.list-card {
  overflow-x: auto;
  border-radius: 12px;
  background: #fff;
}

.cover-image {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.cover-image:hover {
  transform: scale(1.05);
}

.pagination-wrapper {
  margin-top: 25px;
  padding: 20px 0;
  display: flex;
  justify-content: center;
}

.modern-pagination .el-pager li {
  border-radius: 6px;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.modern-pagination .el-pager li:hover {
  transform: scale(1.1);
}

.modern-pagination .el-pager li.is-active {
  background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%);
  border-color: transparent;
}

.modern-pagination .el-pagination__sizes .el-input .el-input__wrapper {
  border-radius: 6px;
}

.modern-pagination .btn-prev,
.modern-pagination .btn-next {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.modern-pagination .btn-prev:hover,
.modern-pagination .btn-next:hover {
  transform: scale(1.1);
  background-color: #f5f7ff;
}

/* ========== 表格增强样式 ========== */
.modern-table .el-table__header th {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  color: #606266;
  font-weight: 600;
  font-size: 14px;
}

.modern-table .el-table__row:hover {
  background-color: #f5f7ff;
}

.modern-table .el-button--small {
  padding: 6px 14px;
  font-size: 13px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.modern-table .el-button--small:hover {
  transform: translateY(-2px);
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.stat-cell {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #606266;
  font-weight: 500;
}

.sheet-name-cell {
  font-weight: 500;
  color: #303133;
}

.no-difficulty {
  color: #c0c4cc;
}
</style>
