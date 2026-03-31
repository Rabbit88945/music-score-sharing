<template>
  <div>
    <div class="card">
      <h2 style="margin-bottom: 20px;">我的投诉</h2>

      <div style="margin-bottom: 20px;">
        <el-button type="primary" @click="handleAdd">我要投诉</el-button>
      </div>

      <div class="card" style="margin-bottom: 5px">
        <el-table :data="data.tableData" stripe>
          <el-table-column prop="content" label="投诉内容" width="300" show-overflow-tooltip></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === '待处理'" type="warning">待处理</el-tag>
              <el-tag v-if="scope.row.status === '已处理'" type="success">已处理</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="time" label="投诉时间" width="180"></el-table-column>
          <el-table-column prop="reply" label="管理员回复" show-overflow-tooltip></el-table-column>
          <el-table-column prop="replyTime" label="回复时间" width="180"></el-table-column>
          <el-table-column prop="adminName" label="回复人" width="100"></el-table-column>
          <el-table-column label="操作" align="center" width="150">
            <template #default="scope">
              <el-button type="info" @click="handleView(scope.row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="card">
        <el-pagination background layout="total,prev, pager, next" v-model:page-size="data.pageSize"
                       @current-change="load" v-model:current-page="data.pageNum" :total="data.total"/>
      </div>
    </div>

    <!-- 提交投诉弹窗 -->
    <el-dialog v-model="data.formVisible" title="提交投诉" width="600px">
      <el-form :model="data.form" label-width="80px" :rules="data.rules" ref="formRef">
        <el-form-item label="投诉内容" prop="content">
          <el-input v-model="data.form.content" type="textarea" :rows="6" placeholder="请输入投诉内容"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.formVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="data.viewVisible" title="投诉详情" width="600px">
      <el-form label-width="80px">
        <el-form-item label="投诉内容">
          <div>{{ data.viewData.content }}</div>
        </el-form-item>
        <el-form-item label="投诉时间">
          <div>{{ data.viewData.time }}</div>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag v-if="data.viewData.status === '待处理'" type="warning">待处理</el-tag>
          <el-tag v-if="data.viewData.status === '已处理'" type="success">已处理</el-tag>
        </el-form-item>
        <el-form-item label="管理员回复" v-if="data.viewData.status === '已处理'">
          <div>{{ data.viewData.reply }}</div>
        </el-form-item>
        <el-form-item label="回复时间" v-if="data.viewData.status === '已处理'">
          <div>{{ data.viewData.replyTime }}</div>
        </el-form-item>
        <el-form-item label="回复人" v-if="data.viewData.status === '已处理'">
          <div>{{ data.viewData.adminName }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.viewVisible = false">关闭</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";

const formRef = ref()
const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  viewVisible: false,
  form: {},
  viewData: {},
  tableData: [],
  rules: {
    content: [
      { required: true, message: '请输入投诉内容', trigger: 'blur' },
      { min: 5, message: '投诉内容至少5个字符', trigger: 'blur' }
    ]
  }
})

// 分页查询
const load = () => {
  request.get('/complaint/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: currentUser.id
    }
  }).then(res => {
    if (res.code === '200'){
      data.tableData = res.data?.list
      data.total = res.data?.total
    }else {
      ElMessage.error(res.msg)
    }
  })
}
load()

// 新增投诉
const handleAdd = () => {
  data.form = {
    userId: currentUser.id
  }
  data.formVisible = true
}

// 提交投诉
const submit = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.post('/complaint/add', data.form).then(res => {
        if (res.code === '200') {
          load()
          ElMessage.success('投诉提交成功，请等待管理员回复')
          data.formVisible = false
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

// 查看详情
const handleView = (row) => {
  data.viewData = JSON.parse(JSON.stringify(row))
  data.viewVisible = true
}

</script>
