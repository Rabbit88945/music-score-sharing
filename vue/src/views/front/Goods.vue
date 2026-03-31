<template>
  <div class="front-container">
    <div style="display: flex; grid-gap: 20px; margin-bottom: 10px">
      <div style="flex: 1; display: flex; align-items: center; grid-gap: 20px">
        <div :class="{'active': null ===data.categoryId}" @click="loadByCategory(null)"
             style="font-size: 16px; padding-bottom: 5px; cursor: pointer">全部</div>
        <div :class="{'active': item.id ===data.categoryId}" @click="loadByCategory(item.id)"
             style="font-size: 16px; padding-bottom: 5px; cursor: pointer" v-for="item in data.categoryList"
             :key="item.id">{{ item.name }}</div>
      </div>
      <div>
        <el-input clearable @clear="load" style="height: 40px; width: 300px" v-model="data.name" placeholder="请输入乐谱名称搜索"></el-input>
        <el-select v-model="data.difficulty" placeholder="乐谱难度" style="height: 40px; width: 120px; margin-left: 5px">
          <el-option label="全部" value=""></el-option>
          <el-option label="简单" value="简单"></el-option>
          <el-option label="中等" value="中等"></el-option>
          <el-option label="困难" value="困难"></el-option>
        </el-select>
        <el-button @click="load" type="primary" style="height: 40px; margin-left: 5px">搜 索</el-button>
      </div>
    </div>

    <div v-if="data.total > 0">
      <el-row :gutter="10">
        <el-col :span="6" v-for="item in data.tableData" :key="item.id" >
          <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="card"
               style="cursor: pointer; width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
            <img :src="item.img" style="width: 100%; height: 200px; border-radius: 5px 5px 0 0">
            <div style="padding: 5px">
              <div class="line1" style="font-size: 18px;margin-bottom: 5px">{{ item.name }}</div>
              
              <div style="display: flex; align-items: center; justify-content: space-between;">
                <span style="margin-left: 10px; color: #666">下载量：{{ item.saleCount }}</span>
                <el-tag 
                  v-if="item.difficulty" 
                  :type="getDifficultyType(item.difficulty)"
                  size="small"
                >
                  {{ item.difficulty }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <div v-if="data.total > 0">
        <el-pagination style="background-color: white; width: fit-content; padding: 10px; border-radius: 5px"
                       layout="total,prev, pager, next" v-model:page-size="data.pageSize"
                       @current-change="load" v-model:current-page="data.pageNum" :total="data.total"/>
      </div>
    </div>
    <div v-else style="padding: 50px; text-align: center; color: #666">暂无数据...</div>
  </div>

</template>

<script setup>
import { reactive} from "vue";
import router from "@/router";
import request from "@/utils/request";

const data = reactive({
  name: router.currentRoute.value.query.name,
  tableData: [],
  pageNum: 1,
  pageSize: 12,
  total: 0,
  categoryId: null,
  categoryList: [],
  difficulty: '',

})

const loadByCategory = (categoryId) => {
  data.categoryId = categoryId
  load()
}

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

// 分页查询
const load = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      categoryId: data.categoryId,
      difficulty: data.difficulty || null,  // 添加难度筛选
      status: '上架'  // 只查询上架商品
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

// 分类数据
const loadCategory = () => {
  request.get('/category/selectAll').then(res => {
    if (res.code === '200'){
      data.categoryList = res.data
    }else {
      ElMessage.error(res.msg)
    }
  })
}
loadCategory()

const clearPathParam = () => {
  let url = location.href
  url = url.replace(/(\?|#)[^'"]*/, '');           //去除参数
  window.history.pushState({},0, url);
}
clearPathParam()

</script>

<style scoped>
.active {
  font-weight: bold;
  color: #8288ff;
  border-bottom: 2px solid #8288ff;
}

.goods-item {
  cursor: pointer;
  transition: all 0.3s;
}

.goods-item:hover {
  transform: scale(1.05);
}
</style>