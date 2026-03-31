<template>
  <div>
    <!--@click 点击事件 触发函数-->
    <div class="card" style="margin-bottom: 5px">
      <el-input style="width: 300px" v-model="data.name" placeholder="请输入名称查询" :prefix-icon="Search"/>
      <el-button @click="load" type="primary" style="margin-left: 10px">查询</el-button>
      <el-button @click="reset" type="info">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button @click="handleAdd" type="info">新增</el-button>
      </div>
      <div>
        <el-table :data="data.tableData" stripe style="width: 100%">
          <el-table-column prop="username" label="账号"/>
          <el-table-column prop="name" label="姓名"/>
          <el-table-column prop="avatar" label="头像">
            <template #default="scope"><!--scope  row 就是行对象-->
              <el-image 
                v-if="scope.row.avatar" 
                style="width: 50px; height: 50px; border-radius: 50%; object-fit: cover;" 
                :src="scope.row.avatar" 
                :preview-src-list="[scope.row.avatar]" 
                preview-teleported
                fit="cover"
              ></el-image>
            </template>
          </el-table-column>
          <el-table-column prop="role" label="角色"/>
          <el-table-column label="操作" width="180px" fixed="right"><!--fixed 固定住-->
            <template #default="scope">
              <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" @click="del(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
    <div class="card">
      <el-pagination v-model:current-page="data.pageNum" v-model:page-size="data.pageSize"
                     @current-change="load" background layout="total,prev, pager, next" :total="data.total"/><!-- total 显示有多少条数据 -->
    </div>

    <!--  表单  -->
                                                                  <!--destroy-on-close关闭时销毁dialog中的元素 -->
    <el-dialog v-model="data.formVisible" title="用户信息" width="35%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item prop="username" label="账号">
          <!--  :disabled="data.form.id !== undefined" 禁用 -->
          <el-input :disabled="data.form.id !== undefined" v-model="data.form.username" placeholder="请输入账号" autocomplete="off" />
        </el-form-item>

        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.form.name" placeholder="请输入姓名" autocomplete="off" />
        </el-form-item>

        <el-form-item prop="avatar" label="头像">
          <el-upload
              :action="bassUrl + '/files/upload'"
              list-type="picture"
              :on-success="handleFileUpload"
          >
            <el-button type="primary">点击上传</el-button>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="save">确定</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { reactive, ref} from "vue";
import { Search } from "@element-plus/icons-vue"
import request from "@/utils/request";
import {ElMessage, ElMessageBox} from "element-plus";

//等于9090
const bassUrl = import.meta.env.VITE_BASE_URL

const formRef = ref()
//ES6语法 定义常量const 数据绑定
const data = reactive({
  name: null,
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  formVisible: false,
  form: {},
  rules: {
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
    ]
  }

})

//分页查询数据的函数 ES6的函数写法
const load = () =>{
  request.get('user/selectPage',{
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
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

const reset = () =>{
  data.name = null
  load()
}

const handleEdit = (row) => {
  // 深拷贝，先把row搞成字符串，然后再弄字符串搞成对象
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

const del = (id) =>{
  ElMessageBox.confirm('您确定删除吗？','删除确认',{ type: 'warning' }).then(res =>{
    request.delete('/user/delete/' + id).then(res =>{
      if (res.code === '200'){
        ElMessage.success('操作成功！')
        load()
      }else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err =>{})
}

const handleAdd = () =>{
  data.form = {}
  data.formVisible = true
}

const add = () => {
  request.post('/user/add',data.form).then(res => {
    if (res.code ==='200'){
      ElMessage.success('操作成功！')
      data.formVisible = false
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
}

const update = () => {
  request.put('/user/update',data.form).then(res => {
    if (res.code ==='200'){
      ElMessage.success('操作成功！')
      data.formVisible = false
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
}

const save = () =>{
  formRef.value.validate((valid)=>{
    if (valid){   //表单校验通过
      if (data.form.id){ //判断确定是新增还是编辑的 如果表单id有值就编辑
        update()
      }else {
        add()
      }

    }
  })
}

//表单头像上传组件的回调函数 res.data里面会储存头像文件上传的url
const handleFileUpload = (res) => {
  data.form.avatar = res.data
}

</script>

<!--后端:
创建数据库
创建entity(实体类,跟数据库对应上,Java里面的字段是驼峰,数据库是下划线)user_name userName
controller(接口层,跟前端交互,通过vue通过axios插件请求后端的数据)再调用service
service(业务逻辑层,写一下判断的业务逻辑,也会做多个表的数据更新,service会调用mapper(Dao)层操作数据)
mapper(数据接口层,全是接口方法,具体的实现在xml里面通过sql语句来实现)
mapper.xml(具体的sql的实现,通过namespace绑定到mapper数据接口层)
-->