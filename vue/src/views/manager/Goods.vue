<template>
  <div>

    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.name" style="width: 300px; margin-right: 10px" placeholder="请输入名称查询"></el-input>
      <el-select style="width: 300px; margin-right: 10px" v-model="data.categoryId" placeholder="请选择乐谱的分类">
        <el-option v-for="item in data.categoryList" :key="item.id" :value="item.id" :label="item.name"></el-option>
      </el-select>
      <el-select style="width: 200px; margin-right: 10px" v-model="data.difficulty" placeholder="请选择难度">
        <el-option label="简单" value="简单"></el-option>
        <el-option label="中等" value="中等"></el-option>
        <el-option label="困难" value="困难"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table :data="data.tableData" stripe :cell-style="{backgroundColor:'#efeffa'}">
        <el-table-column prop="name" label="名称" show-overflow-tooltip width="200px"></el-table-column>
        <el-table-column prop="img" label="图片" width="120px">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]"
                      preview-teleported style="width: 100px; height: 100px"></el-image>
          </template>
        </el-table-column>

        <el-table-column prop="description" label="简介" show-overflow-tooltip width="200px"></el-table-column>
        <el-table-column prop="categoryName" label="分类名称" width="120px"></el-table-column>
        <el-table-column prop="difficulty" label="难度" width="100px"></el-table-column>
        <el-table-column prop="views" label="浏览量" width="100px"></el-table-column>
        <el-table-column prop="saleCount" label="下载量" width="100px"></el-table-column>
        <el-table-column prop="status" label="上架状态" width="100px"></el-table-column>
        <el-table-column label="推荐" width="100px">
          <template #default="scope">
            <el-switch @change="updateRecommend(scope.row)" style="--el-switch-on-color: #13ce66" v-model="scope.row.recommendActive"
                       active-text="是" inactive-text="否"></el-switch>
          </template>
        </el-table-column>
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

    <el-dialog title="乐谱信息" width="60%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item prop="name" label="名称">
          <el-input v-model="data.form.name" placeholder="请输入名称"></el-input>
        </el-form-item>
        <el-form-item prop="img" label="图片">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>

        <el-form-item prop="description" label="简介">
          <el-input type="textarea" :rows="3" v-model="data.form.description" placeholder="请输入简介"></el-input>
        </el-form-item>

        <el-form-item prop="categoryId" label="分类">
          <el-select style="width: 100%" v-model="data.form.categoryId">
            <el-option v-for="item in data.categoryList" :key="item.id" :value="item.id" :label="item.name"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="difficulty" label="难度">
          <el-radio-group v-model="data.form.difficulty">
            <el-radio-button label="简单" value="简单"></el-radio-button>
            <el-radio-button label="中等" value="中等"></el-radio-button>
            <el-radio-button label="困难" value="困难"></el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="status" label="上架状态">
          <el-radio-group v-model="data.form.status">
            <el-radio-button label="上架" value="上架"></el-radio-button>
            <el-radio-button label="下架" value="下架"></el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="content" label="详情">
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 500px; overflow-y: hidden;"
                v-model="data.form.content"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
          </div>
        </el-form-item>
        <el-form-item label="文档">
          <el-upload 
            :action="docUploadUrl" 
            :on-success="handleDocSuccess"
            :before-upload="beforeDocUpload"
            list-type="text"
            :limit="1">
            <el-button type="primary">上传文档</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传Word和PDF文档</div>
            </template>
          </el-upload>
          <div v-if="data.form.document" style="margin-top: 10px;">
            <el-link :href="data.form.document" target="_blank" type="primary">{{ getFileName(data.form.document) }}</el-link>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

    <el-dialog title="乐谱详情" v-model="data.viewVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <div class="editor-content-view" style="padding: 20px" v-html="data.content"></div>
      <template #footer>
    <span class="dialog-footer">
      <el-button @click="data.viewVisible = false">关 闭</el-button>
    </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>

import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import '@wangeditor/editor/dist/css/style.css' // 引入 css
import {onBeforeUnmount, shallowRef} from "vue";
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

// 文件上传的接口地址
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'
// 文档上传的接口地址
const docUploadUrl = import.meta.env.VITE_BASE_URL + '/files/uploadDoc'
const formRef = ref()

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  categoryList: [],
  name: null,
  categoryId: null,
  difficulty: null,  // 新增难度筛选字段
  viewVisible: false,
  content: null,
  rules: {
    name: [
      { required: true, message: '请输入名称', trigger: 'blur' }
    ],
    img: [
      { required: true, message: '请输入图片', trigger: 'blur' }
    ],

    description: [
      { required: true, message: '请输入简介', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请输入详情', trigger: 'blur' }
    ],
    categoryId: [
      { required: true, message: '请输入分类ID', trigger: 'change' }
    ],
    difficulty: [
      { required: true, message: '请选择难度', trigger: 'change' }
    ],
  }
})

/* wangEditor5 初始化开始 */
const baseUrl = import.meta.env.VITE_BASE_URL
const editorRef = shallowRef()  // 编辑器实例，必须用 shallowRef
const mode = 'default'
const editorConfig = { MENU_CONF: {} }

// 图片上传配置
editorConfig.MENU_CONF['uploadImage'] = {
  server: baseUrl + '/files/wang/upload',  // 服务端图片上传接口
  fieldName: 'file'  // 服务端图片上传接口参数
}
// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄漏
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
// 记录 editor 实例，重要！
const handleCreated = (editor) => {
  editorRef.value = editor
}
/* wangEditor5 初始化结束 */

const view = (content) => {
  data.content = content
  data.viewVisible = true
}

// 处理文件上传的钩子
const handleImgSuccess = (res) => {
  data.form.img = res.data  // res.data就是文件上传返回的文件路径，获取到路径后赋值表单的属性
}

// 处理文档上传成功的钩子
const handleDocSuccess = (res) => {
  data.form.document = res.data  // res.data就是文档上传返回的文件路径
}

// 文档上传前的钩子，验证文件类型
const beforeDocUpload = (file) => {
  const extension = file.name.split('.').pop().toLowerCase()
  const isDoc = extension === 'doc' || extension === 'docx'
  const isPdf = extension === 'pdf'
  
  if (!isDoc && !isPdf) {
    ElMessage.error('只能上传Word文档或PDF文件!')
    return false
  }
  return true
}

// 获取文件名
const getFileName = (filePath) => {
  if (!filePath) return ''
  const parts = filePath.split('/')
  return parts[parts.length - 1]
}

request.get('/category/selectAll').then(res => {
  data.categoryList = res.data
})

// 分页查询
const load = () => {
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    name: data.name,
    categoryId: data.categoryId
    // 不传递difficulty参数，除非它有值
  };
  
  // 只有当data.difficulty有值时才添加difficulty参数
  if (data.difficulty) {
    params.difficulty = data.difficulty;
  }
  
  request.get('/goods/selectPage', {
    params: params
  }).then(res => {
    if (res.code === '200'){
      data.tableData = res.data?.list
      data.tableData.forEach(v => {
        v.recommendActive = v.recommend === '是'
      })
      data.total = res.data?.total
    }else {
      ElMessage.error(res.msg)
    }
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = { status: '上架', recommend: '否', document: '', difficulty: '简单'}  // 默认难度设为简单
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 推荐状态更新（移除对 data.form 的依赖）
const updateRecommend = (row) => {
  // 直接构造当前行的更新参数，不修改 data.form
  const updateParams = {
    id: row.id,
    recommend: row.recommendActive ? '是' : '否'
  };
  // 单独调用更新接口，传入当前行的参数
  request.put('/goods/update', updateParams).then(res => {
    if (res.code === '200') {
      load(); // 重新加载表格数据，刷新状态
      ElMessage.success('推荐状态更新成功');
    } else {
      ElMessage.error(res.msg);
      // 失败时回滚开关状态（避免界面和数据库不一致）
      row.recommendActive = !row.recommendActive;
    }
  });
};

// 新增保存
const add = () => {
  request.post('/goods/add', data.form).then(res => {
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
  request.put('/goods/update', data.form).then(res => {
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
      // data.form有id就是更新，没有就是新增
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/goods/delete/' + id).then(res => {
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
  data.name = null
  data.categoryId = null
  data.difficulty = null  // 重置难度筛选
  load()
}
</script>