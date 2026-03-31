<template>
  <div>

    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.content" style="width: 300px; margin-right: 10px" placeholder="请输入投诉内容查询"></el-input>
      <el-input v-model="data.userName" style="width: 300px; margin-right: 10px" placeholder="请输入投诉人查询"></el-input>
      <el-select v-model="data.status" style="width: 200px; margin-right: 10px" placeholder="请选择状态" clearable>
        <el-option label="待处理" value="待处理"></el-option>
        <el-option label="已处理" value="已处理"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="userName" label="投诉人" width="120"></el-table-column>
        <el-table-column prop="userAvatar" label="头像" width="80">
          <template #default="scope">
            <el-image style="width: 40px; height: 40px; border-radius: 50%" :src="scope.row.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" :preview-src-list="[scope.row.userAvatar]" preview-teleported></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="投诉内容" width="250" show-overflow-tooltip></el-table-column>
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
        <el-table-column label="操作" align="center" width="200">
          <template #default="scope">
            <el-button type="primary" @click="handleReply(scope.row)" v-if="scope.row.status === '待处理'">回复</el-button>
            <el-button type="info" @click="handleReply(scope.row)" v-else>查看回复</el-button>
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination background layout="total,prev, pager, next" v-model:page-size="data.pageSize"
                     @current-change="load" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="data.formVisible" :title="data.title" width="600px">
      <el-form :model="data.form" label-width="80px">
        <el-form-item label="投诉人">
          <span>{{ data.form.userName }}</span>
        </el-form-item>
        <el-form-item label="投诉内容">
          <el-input v-model="data.form.content" type="textarea" :rows="4" readonly></el-input>
        </el-form-item>
        <el-form-item label="投诉时间">
          <span>{{ data.form.time }}</span>
        </el-form-item>
        <el-form-item label="管理员回复" v-if="data.form.status === '待处理'">
          <el-input v-model="data.form.reply" type="textarea" :rows="4" placeholder="请输入回复内容"></el-input>
        </el-form-item>
        <el-form-item label="管理员回复" v-else>
          <el-input v-model="data.form.reply" type="textarea" :rows="4" readonly></el-input>
        </el-form-item>
        <el-form-item label="回复时间" v-if="data.form.status === '已处理'">
          <span>{{ data.form.replyTime }}</span>
        </el-form-item>
        <el-form-item label="回复人" v-if="data.form.status === '已处理'">
          <span>{{ data.form.adminName }}</span>
        </el-form-item>
      </el-form>
      <template #footer v-if="data.form.status === '待处理'">
        <el-button @click="data.formVisible = false">取消</el-button>
        <el-button type="primary" @click="saveReply">确认回复</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  title: '投诉回复',
  content: null,
  userName: null,
  status: null
})

const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

// 分页查询
const load = () => {
  request.get('/complaint/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      content: data.content,
      userName: data.userName,
      status: data.status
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

// 回复
const handleReply = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  if (row.status === '待处理') {
    data.title = '回复投诉'
    data.form.reply = ''
  } else {
    data.title = '查看回复'
  }
  data.formVisible = true
}

// 保存回复
const saveReply = () => {
  if (!data.form.reply) {
    ElMessage.warning('请输入回复内容')
    return
  }
  data.form.adminId = currentUser.id
  data.form.adminName = currentUser.name
  data.form.replyTime = new Date().toLocaleString()
  data.form.status = '已处理'
  request.put('/complaint/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('回复成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/complaint/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.content = null
  data.userName = null
  data.status = null
  load()
}

</script>
