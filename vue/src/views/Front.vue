<template>
  <div>
    <div style="height: 60px; background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%); display: flex; align-items: center; ">
      <div style="width: 20%">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">音谱派对系统</div>
        </div>
      </div>
      <div style="width: 65%; height: 60px; display: flex; align-items: center">
        <div style="flex: 1">
          <el-menu router :default-active="router.currentRoute.value.path" style="background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%)" ellipsis mode="horizontal">
            <el-menu-item index="/front/home">首页</el-menu-item>
            <el-menu-item index="/front/goods">精选乐谱</el-menu-item>
            <el-menu-item index="/front/messageList">消息</el-menu-item>
            <el-menu-item index="/front/userCollect">我的收藏</el-menu-item>
            <el-menu-item index="/front/mySheets">我的乐谱</el-menu-item>
            <el-menu-item index="/front/userComment">我的评价</el-menu-item>
          </el-menu>
        </div>
        <div style="width: fit-content" v-if="router.currentRoute.value.path !== '/front/goods'">
          <el-input @keyup.enter="search" prefix-icon="Search" style="width: 300px; height: 40px; padding-left: 10px" v-model="data.goodsName" placeholder="请输入乐谱名称查询"></el-input>
        </div>
      </div>
      <div style="width: 20%; text-align: right; padding-right: 10px; display: flex; align-items: center; justify-content: flex-end;">
        <el-button 
          class="upload-btn"
          @click="router.push('/front/uploadSheet')"
                  
        >上传乐谱</el-button>
        <el-dropdown>
          <div style="display: flex; align-items: center;">
            <img style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover;" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
            <span style="color: #fff; margin-left: 5px">{{ data.user.name || '未登录用户' }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click.native="router.push('/front/person')">个人信息</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/password')">修改密码</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/userComplaint')">我的投诉</el-dropdown-item>
              <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

      </div>
    </div>

    <div style="background-color: #f8f8ff">
      <router-view @updateUser="updateUser"/>
    </div>

    <Footer  />
  </div>
</template>


<script setup>
import { reactive } from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";
import Footer from "@/components/Footer.vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  goodsName: null
})

const search = () => {
  if (data.goodsName) {
    router.push('/front/goods?name=' + data.goodsName)
    data.goodsName = null
  }
}

if (!data.user?.id) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const logout = () => {
  localStorage.removeItem('system-user')
  router.push('/login')
  ElMessage.success('退出成功')
}

//更新font里面的User对象为最新值
const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
}

</script>

<!--cursor: pointer; 鼠标移入样式-->
<style>
.el-tooltip__trigger{
  cursor: pointer;
  outline: none !important;
}
.el-menu--horizontal .el-menu-item{
  color: white;
}
.el-menu--horizontal {
  border: none !important;
}
.el-menu--horizontal .el-menu-item {
  border: none;
  height: 60px;
}
.el-menu--horizontal .el-menu-item.is-active {
  color: white !important;
  background-color: rgba(255, 255, 255, 0.25) !important;
  border-bottom: 4px solid white;
  font-weight: 600;
}
.el-menu--horizontal .el-menu-item:not(.is-active):hover {
  color: white;
  background: rgba(255, 255, 255, 0.15)!important;
}

/* 上传乐谱按钮样式 */
.upload-btn {
  background: linear-gradient(135deg, #ffffff 0%, #f0f9ff 100%);
  color: #0ea5e9;
  border: none;
  padding: 8px 20px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 6px;
  margin-right: 10px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(14, 165, 233, 0.2);
}

.upload-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(14, 165, 233, 0.35);
  background: linear-gradient(135deg, #f0f9ff 0%, #ffffff 100%);
}


</style>