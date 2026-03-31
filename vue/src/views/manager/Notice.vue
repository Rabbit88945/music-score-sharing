<template>
  <div>

    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.title" style="width: 300px; margin-right: 10px" placeholder="请输入公告标题查询"></el-input>
      <el-input v-model="data.adminName" style="width: 200px; margin-right: 10px" placeholder="请输入管理员姓名查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增公告</el-button>
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="title" label="公告标题" show-overflow-tooltip></el-table-column>
        <el-table-column prop="content" label="公告内容" show-overflow-tooltip width="300px"></el-table-column>
        <el-table-column prop="adminName" label="发布管理员" width="120px"></el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160px"></el-table-column>
        <el-table-column label="操作" align="center" width="160px">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination background layout="total,prev, pager, next" v-model:page-size="data.pageSize"
                     @current-change="load" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="公告信息" width="50%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="data.form.title" placeholder="请输入公告标题"></el-input>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="data.form.content" type="textarea" :rows="6" placeholder="请输入公告内容"></el-input>
        </el-form-item>
        <el-form-item label="发布管理员" prop="adminName">
          <el-input v-model="data.form.adminName" placeholder="请输入管理员姓名" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  title: null,
  adminName: null,
  rules: {
    title: [
      { required: true, message: '请输入公告标题', trigger: 'blur' },
    ],
    content: [
      { required: true, message: '请输入公告内容', trigger: 'blur' },
    ]
  }
})

// 获取当前登录的管理员信息
const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

// 分页查询
const load = () => {
  request.get('/notice/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title,
      adminName: data.adminName
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = {
    adminName: currentUser.name || ''
  }
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  // 设置管理员 ID 和姓名
  data.form.adminId = currentUser.id
  data.form.adminName = currentUser.name
  
  request.post('/notice/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存
const update = () => {
  request.put('/notice/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      // data.form 有 id 就是更新，没有就是新增
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/notice/delete/' + id).then(res => {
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
  data.title = null
  data.adminName = null
  load()
}

</script>
