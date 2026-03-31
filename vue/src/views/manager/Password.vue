<template>
  <div class="password-container">
    <div class="card">
      <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="100px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item prop="password" label="原密码">
          <el-input v-model="data.user.password" autocomplete="off" show-password />
        </el-form-item>

        <el-form-item prop="newPassword" label="新密码">
          <el-input v-model="data.user.newPassword" autocomplete="off" show-password />
        </el-form-item>

        <el-form-item prop="confirmPassword" label="确认新密码">
          <el-input v-model="data.user.confirmPassword" autocomplete="off" show-password />
        </el-form-item>
        <div style="text-align: center;">
          <el-button type="primary" size="large" @click="updatePassword">保 存</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {reactive,ref} from "vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";


const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  rules: {
    password: [
      { required: true, message: '请输入原密码', trigger: 'blur' },
    ],
    newPassword: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
    ],
    confirmPassword: [
      { required: true, message: '请确认新密码', trigger: 'blur' },
    ]
  }
})

const updatePassword = () => {
  if (data.user.newPassword !==data.user.confirmPassword) {
    ElMessage.warning('两次输入的新密码不同，请确认！')
    return
  }
  request.put('/updatePassword', data.user).then(res => {
    if (res.code === '200') {
      ElMessage.success('更新成功')
      logout()
    } else {
      ElMessage.error(res.msg)
    }
  })
}
const logout = () => {
  router.push('/login')
  localStorage.removeItem('system-user')
}
</script>

<style scoped>
.password-container {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  min-height: calc(100vh - 120px);
  padding-top: 40px;
}

.card {
  width: 45%;
  max-width: 600px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  background: #fff;
  padding: 20px;
}
</style>