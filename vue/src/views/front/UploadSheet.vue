<template>
  <div class="upload-container">
    <div class="card" style="padding: 20px;">
      <h2>{{ isEdit ? '编辑乐谱' : '上传乐谱' }}</h2>
      
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="120px" style="max-width: 600px; margin-top: 20px;">
        <el-form-item label="乐谱名称" prop="name">
          <el-input v-model="data.form.name" placeholder="请输入乐谱名称" />
        </el-form-item>
        
        <el-form-item label="乐谱分类" prop="categoryId">
          <el-select v-model="data.form.categoryId" placeholder="请选择乐谱分类" style="width: 100%">
            <el-option
              v-for="category in data.categories"
              :key="category.id"
              :label="category.name"
              :value="category.id">
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="乐谱难度" prop="difficulty">
          <el-select v-model="data.form.difficulty" placeholder="请选择乐谱难度" style="width: 100%">
            <el-option label="简单" value="简单"></el-option>
            <el-option label="中等" value="中等"></el-option>
            <el-option label="困难" value="困难"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="乐谱简介" prop="description">
          <el-input 
            type="textarea" 
            :rows="4" 
            v-model="data.form.description" 
            placeholder="请输入乐谱简介" />
        </el-form-item>
        
        <el-form-item prop="content" label="乐谱详情">
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 300px; overflow-y: hidden;"
                v-model="data.form.content"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
          </div>
        </el-form-item>
        
        <el-form-item prop="img" label="乐谱预览图">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="乐谱文档">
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
        
        <el-form-item>
          <el-button type="primary" @click="submitForm">提交上传</el-button>
          <el-button @click="handleResetClick">{{ data.id ? '退出' : '重置' }}</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import router from "@/router";
import { ElMessage, ElMessageBox } from "element-plus";
import '@wangeditor/editor/dist/css/style.css' // 引入 css
import { onBeforeUnmount, shallowRef } from "vue";
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const formRef = ref();

// 文件上传的接口地址
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'
// 文档上传的接口地址
const docUploadUrl = import.meta.env.VITE_BASE_URL + '/files/uploadDoc'

// 从 URL 获取乐谱 ID（如果是编辑模式）
const routeId = router.currentRoute.value.query.id;

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: routeId,
  form: {
    name: '',
    categoryId: '',
    difficulty: '',
    description: '',
    content: '',
    img: '',
    document: ''
  },
  categories: [],
  rules: {
    name: [
      { required: true, message: '请输入乐谱名称', trigger: 'blur' }
    ],
    description: [
      { required: true, message: '请输入乐谱简介', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请输入乐谱详情', trigger: 'blur' }
    ],
    categoryId: [
      { required: true, message: '请选择乐谱分类', trigger: 'change' }
    ],
    difficulty: [
      { required: true, message: '请选择乐谱难度', trigger: 'change' }
    ],
    img: [
      { required: true, message: '请上传乐谱预览图', trigger: 'change' }
    ],
    document: [
      { required: true, message: '请上传乐谱文档', trigger: 'change' }
    ]
  }
});

// 文档文件列表
const docFileList = ref([]);

// 加载分类数据
const loadCategories = () => {
  request.get('/category/selectAll').then(res => {
    if (res.code === '200') {
      data.categories = res.data || [];
      
      // 如果是编辑模式，加载乐谱数据
      if (data.id) {
        loadGoodsData();
      }
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 加载乐谱数据（编辑模式）
const loadGoodsData = () => {
  request.get('/goods/selectById/' + data.id).then(res => {
    if (res.code === '200' && res.data) {
      const goods = res.data;
      // 填充表单数据
      data.form = {
        name: goods.name || '',
        categoryId: goods.categoryId || '',
        difficulty: goods.difficulty || '',
        description: goods.description || '',
        content: goods.content || '',
        img: goods.img || '',
        document: goods.document || ''
      };
      
      console.log('加载乐谱数据成功:', goods);
    } else {
      ElMessage.error('加载乐谱数据失败');
    }
  }).catch(err => {
    console.error('加载乐谱数据异常:', err);
    ElMessage.error('加载失败');
  });
};

// 文档文件列表
// const docFileList = ref([]);

loadCategories();

/* wangEditor5 初始化开始 */
const editorRef = shallowRef()  // 编辑器实例，必须用 shallowRef
const mode = 'default'
const editorConfig = { MENU_CONF: {} }

const baseUrl = import.meta.env.VITE_BASE_URL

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



// 处理退出按钮点击
const handleResetClick = () => {
  // 如果是编辑模式，显示确认对话框
  if (data.id) {
    ElMessageBox.confirm(
      '确定要退出吗？未保存的更改将不会被保存！',
      '退出确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    ).then(() => {
      // 用户点击确定，执行重置操作
      resetForm();
    }).catch(() => {
      // 用户点击取消，不做任何操作
    });
  } else {
    // 新增模式，直接重置
    resetForm();
  }
};

// 提交表单
const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (!data.id) {
        // 新增模式
        data.form.store = 0; // 新上传的乐谱库存设为 0
        data.form.userId = data.user.id; // 设置上传者 ID
        data.form.views = 0; // 浏览量初始化为 0
        data.form.saleCount = 0; // 下载量初始化为 0
        data.form.collectCount = 0; // 收藏数初始化为 0
        data.form.commentCount = 0; // 评论数初始化为 0
        data.form.status = '上架'; // 默认上架状态
        
        request.post('/goods/add', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('乐谱上传成功！');
            resetForm();
          } else {
            ElMessage.error(res.msg || '上传失败');
          }
        }).catch(err => {
          ElMessage.error('上传失败：' + err.message);
        });
      } else {
        // 编辑模式
        data.form.id = data.id; // 设置乐谱 ID
        
        request.put('/goods/update', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('乐谱更新成功！');
            // 返回我的乐谱页面
            setTimeout(() => {
              router.push('/front/mySheets');
            }, 500);
          } else {
            ElMessage.error(res.msg || '更新失败');
          }
        }).catch(err => {
          ElMessage.error('更新失败：' + err.message);
        });
      }
    }
  });
};

// 获取文件名
const getFileName = (filePath) => {
  if (!filePath) return ''
  const parts = filePath.split('/')
  return parts[parts.length - 1]
}

// 重置表单
const resetForm = () => {
  // 清空富文本编辑器内容
  if (editorRef.value) {
    editorRef.value.clear();
  }
  
  // 如果是编辑模式，重置后返回列表页
  if (data.id) {
    router.push('/front/mySheets');
    return;
  }
  
  // 新增模式，清空表单并重置验证状态
  data.form = {
    name: '',
    categoryId: '',
    difficulty: '',
    description: '',
    content: '',
    img: '',
    document: ''
  };
  
  // 重置表单验证状态
  if (formRef.value) {
    formRef.value.clearValidate();
  }
  
  // 滚动到页面顶部
  window.scrollTo({ top: 0, behavior: 'smooth' });
};
</script>

<style scoped>
.upload-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.avatar-uploader {
  width: 178px;
  height: 178px;
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload {
  width: 178px;
  height: 178px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.upload-doc {
  width: 100%;
}
</style>