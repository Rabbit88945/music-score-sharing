<template>
  <div>
    <!-- 修订建议审核 -->
    <div class="card" style="margin-bottom: 20px;">
      <h3 style="margin-bottom: 15px">修订建议审核</h3>
      <div style="margin-bottom: 10px;">
        <el-select v-model="data.revisionStatus" placeholder="状态筛选" clearable @change="loadRevisionList" style="width: 150px; margin-right: 10px">
          <el-option label="待审核" value="待审核"></el-option>
          <el-option label="已通过" value="已通过"></el-option>
          <el-option label="已拒绝" value="已拒绝"></el-option>
        </el-select>
        <el-button type="primary" @click="loadRevisionList">查询</el-button>
      </div>
      <el-table :data="data.revisionTableData" stripe :cell-style="{backgroundColor:'#efeffa'}">
        <el-table-column prop="goodsName" label="乐谱名称" show-overflow-tooltip width="200px"></el-table-column>
        <el-table-column prop="userName" label="提交人" width="120px"></el-table-column>
        <el-table-column prop="content" label="修订内容" show-overflow-tooltip min-width="300px"></el-table-column>
        <el-table-column prop="status" label="状态" width="100px">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180px"></el-table-column>
        <el-table-column label="操作" align="center" width="200px">
          <template #default="scope">
            <el-button v-if="scope.row.status === '待审核'" type="success" size="small" @click="handleApproveRevision(scope.row)">通过</el-button>
            <el-button v-if="scope.row.status === '待审核'" type="danger" size="small" @click="handleRejectRevision(scope.row)">拒绝</el-button>
            <el-button size="small" @click="viewRevisionDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 20px">
        <el-pagination layout="total,prev, pager, next" v-model:page-size="data.revisionPageSize"
                       @current-change="loadRevisionList" v-model:current-page="data.revisionPageNum" :total="data.revisionTotal"/>
      </div>
    </div>

    <!-- 改编版本审核 -->
    <div class="card">
      <h3 style="margin-bottom: 15px">改编版本审核</h3>
      <div style="margin-bottom: 10px;">
        <el-select v-model="data.adaptationStatus" placeholder="状态筛选" clearable @change="loadAdaptationList" style="width: 150px; margin-right: 10px">
          <el-option label="待审核" value="待审核"></el-option>
          <el-option label="已通过" value="已通过"></el-option>
          <el-option label="已拒绝" value="已拒绝"></el-option>
        </el-select>
        <el-button type="primary" @click="loadAdaptationList">查询</el-button>
      </div>
      <el-table :data="data.adaptationTableData" stripe :cell-style="{backgroundColor:'#efeffa'}">
        <el-table-column prop="goodsName" label="乐谱名称" show-overflow-tooltip width="150px"></el-table-column>
        <el-table-column prop="versionName" label="版本名称" show-overflow-tooltip width="150px"></el-table-column>
        <el-table-column prop="userName" label="创作者" width="120px"></el-table-column>
        <el-table-column prop="description" label="版本描述" show-overflow-tooltip min-width="200px"></el-table-column>
        <el-table-column prop="level" label="层级" width="80px">
          <template #default="scope">
            <span v-if="scope.row.level === 0">原版</span>
            <span v-else>第{{ scope.row.level + 1 }}代</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100px">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180px"></el-table-column>
        <el-table-column label="操作" align="center" width="200px">
          <template #default="scope">
            <el-button v-if="scope.row.status === '待审核'" type="success" size="small" @click="handleApproveAdaptation(scope.row)">通过</el-button>
            <el-button v-if="scope.row.status === '待审核'" type="danger" size="small" @click="handleRejectAdaptation(scope.row)">拒绝</el-button>
            <el-button size="small" @click="viewAdaptationDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 20px">
        <el-pagination layout="total,prev, pager, next" v-model:page-size="data.adaptationPageSize"
                       @current-change="loadAdaptationList" v-model:current-page="data.adaptationPageNum" :total="data.adaptationTotal"/>
      </div>
    </div>

    <!-- 审核对话框 -->
    <el-dialog title="审核意见" width="40%" v-model="data.reviewDialogVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="reviewFormRef" :model="data.reviewForm" label-width="100px">
        <el-form-item label="审核意见">
          <el-input type="textarea" :rows="4" v-model="data.reviewForm.adminComment" placeholder="请输入审核意见（选填）"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.reviewDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmReview">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="详细信息" width="60%" v-model="data.detailDialogVisible" :close-on-click-modal="false" destroy-on-close>
      <div v-if="data.currentDetailType === 'revision'">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="乐谱名称">{{ data.revisionDetail.goodsName }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ data.revisionDetail.userName }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ data.revisionDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(data.revisionDetail.status)">{{ data.revisionDetail.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="修订内容" :span="2">
            <div style="white-space: pre-wrap;">{{ data.revisionDetail.content }}</div>
          </el-descriptions-item>
          <el-descriptions-item v-if="data.revisionDetail.adminComment" label="审核意见" :span="2">
            {{ data.revisionDetail.adminComment }}
          </el-descriptions-item>
          <el-descriptions-item v-if="data.revisionDetail.reviewerName" label="审核人" :span="2">
            {{ data.revisionDetail.reviewerName }}
          </el-descriptions-item>
          <el-descriptions-item v-if="data.revisionDetail.reviewTime" label="审核时间" :span="2">
            {{ data.revisionDetail.reviewTime }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-if="data.currentDetailType === 'adaptation'">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="乐谱名称">{{ data.adaptationDetail.goodsName }}</el-descriptions-item>
          <el-descriptions-item label="版本名称">{{ data.adaptationDetail.versionName }}</el-descriptions-item>
          <el-descriptions-item label="创作者">{{ data.adaptationDetail.userName }}</el-descriptions-item>
          <el-descriptions-item label="层级">
            <span v-if="data.adaptationDetail.level === 0">原版</span>
            <span v-else>第{{ data.adaptationDetail.level + 1 }}代</span>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ data.adaptationDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(data.adaptationDetail.status)">{{ data.adaptationDetail.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="版本描述" :span="2">
            {{ data.adaptationDetail.description || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="改编内容" :span="2">
            <div style="white-space: pre-wrap;">{{ data.adaptationDetail.content || '无' }}</div>
          </el-descriptions-item>
          <el-descriptions-item v-if="data.adaptationDetail.img" label="封面图片" :span="2">
            <el-image :src="data.adaptationDetail.img" :preview-src-list="[data.adaptationDetail.img]" 
                      style="width: 200px; height: 150px" fit="cover"></el-image>
          </el-descriptions-item>
          <el-descriptions-item v-if="data.adaptationDetail.document" label="文档" :span="2">
            <el-link :href="data.adaptationDetail.document" target="_blank" type="primary">下载文档</el-link>
          </el-descriptions-item>
          <el-descriptions-item v-if="data.adaptationDetail.adminComment" label="审核意见" :span="2">
            {{ data.adaptationDetail.adminComment }}
          </el-descriptions-item>
          <el-descriptions-item v-if="data.adaptationDetail.reviewerName" label="审核人" :span="2">
            {{ data.adaptationDetail.reviewerName }}
          </el-descriptions-item>
          <el-descriptions-item v-if="data.adaptationDetail.reviewTime" label="审核时间" :span="2">
            {{ data.adaptationDetail.reviewTime }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";

const reviewFormRef = ref();

const data = reactive({
  // 修订审核相关
  revisionTableData: [],
  revisionPageNum: 1,
  revisionPageSize: 10,
  revisionTotal: 0,
  revisionStatus: null,
  
  // 改编版本相关
  adaptationTableData: [],
  adaptationPageNum: 1,
  adaptationPageSize: 10,
  adaptationTotal: 0,
  adaptationStatus: null,
  
  // 审核对话框
  reviewDialogVisible: false,
  reviewForm: {},
  currentReviewType: null, // 'revision' or 'adaptation'
  currentReviewId: null,
  
  // 详情对话框
  detailDialogVisible: false,
  currentDetailType: null,
  revisionDetail: {},
  adaptationDetail: {}
});

// 获取状态标签类型
const getStatusType = (status) => {
  if (status === '已通过') {
    return 'success';
  } else if (status === '已拒绝') {
    return 'danger';
  } else {
    return 'warning';
  }
};

// ========== 修订建议相关方法 ==========

// 加载修订建议列表
const loadRevisionList = () => {
  request.get('/revisionSuggestion/selectPage', {
    params: {
      pageNum: data.revisionPageNum,
      pageSize: data.revisionPageSize,
      status: data.revisionStatus
    }
  }).then(res => {
    if (res.code === '200') {
      data.revisionTableData = res.data.list;
      data.revisionTotal = res.data.total;
    }
  });
};
loadRevisionList();

// 通过修订建议
const handleApproveRevision = (row) => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');
  data.currentReviewType = 'revision';
  data.currentReviewId = row.id;
  data.reviewForm = {};
  data.reviewDialogVisible = true;
};

// 拒绝修订建议
const handleRejectRevision = (row) => {
  ElMessageBox.confirm('确定要拒绝这条修订建议吗？', '确认操作', { type: 'warning' }).then(() => {
    const user = JSON.parse(localStorage.getItem('system-user') || '{}');
    data.currentReviewType = 'revision';
    data.currentReviewId = row.id;
    data.reviewForm = {};
    data.reviewDialogVisible = true;
  });
};

// 查看修订详情
const viewRevisionDetail = (row) => {
  request.get('/revisionSuggestion/selectById/' + row.id).then(res => {
    if (res.code === '200') {
      data.revisionDetail = res.data;
      data.currentDetailType = 'revision';
      data.detailDialogVisible = true;
    }
  });
};

// ========== 改编版本相关方法 ==========

// 加载改编版本列表
const loadAdaptationList = () => {
  request.get('/adaptationVersion/selectPage', {
    params: {
      pageNum: data.adaptationPageNum,
      pageSize: data.adaptationPageSize,
      status: data.adaptationStatus
    }
  }).then(res => {
    if (res.code === '200') {
      data.adaptationTableData = res.data.list;
      data.adaptationTotal = res.data.total;
    }
  });
};
loadAdaptationList();

// 通过改编版本
const handleApproveAdaptation = (row) => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');
  data.currentReviewType = 'adaptation';
  data.currentReviewId = row.id;
  data.reviewForm = {};
  data.reviewDialogVisible = true;
};

// 拒绝改编版本
const handleRejectAdaptation = (row) => {
  ElMessageBox.confirm('确定要拒绝这个改编版本吗？', '确认操作', { type: 'warning' }).then(() => {
    const user = JSON.parse(localStorage.getItem('system-user') || '{}');
    data.currentReviewType = 'adaptation';
    data.currentReviewId = row.id;
    data.reviewForm = {};
    data.reviewDialogVisible = true;
  });
};

// 查看改编版本详情
const viewAdaptationDetail = (row) => {
  request.get('/adaptationVersion/selectById/' + row.id).then(res => {
    if (res.code === '200') {
      data.adaptationDetail = res.data;
      data.currentDetailType = 'adaptation';
      data.detailDialogVisible = true;
    }
  });
};

// ========== 通用审核方法 ==========

// 确认审核
const confirmReview = () => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');
  
  if (data.currentReviewType === 'revision') {
    // 审核修订建议
    request.post(`/revisionSuggestion/approve/${data.currentReviewId}`, null, {
      params: {
        reviewerId: user.id,
        reviewerName: user.name,
        adminComment: data.reviewForm.adminComment || ''
      }
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功');
        data.reviewDialogVisible = false;
        loadRevisionList();
      } else {
        ElMessage.error(res.msg);
      }
    });
  } else if (data.currentReviewType === 'adaptation') {
    // 审核改编版本
    request.post(`/adaptationVersion/approve/${data.currentReviewId}`, null, {
      params: {
        reviewerId: user.id,
        reviewerName: user.name,
        adminComment: data.reviewForm.adminComment || ''
      }
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功');
        data.reviewDialogVisible = false;
        loadAdaptationList();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }
};

</script>

<style scoped>
h3 {
  color: #333;
  font-size: 18px;
  margin: 0;
}
</style>
