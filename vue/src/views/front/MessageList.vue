<template>
  <div style="display: flex; height: calc(100vh - 50px); gap: 10px; padding: 10px;">
    <!-- 左侧聊天列表 -->
    <div style="width: 350px; background: white; border-radius: 10px; overflow: hidden; display: flex; flex-direction: column;">
      <div style="padding: 15px; border-bottom: 1px solid #f0f0f0;">
        <h3 style="margin: 0; font-size: 18px; color: #333;">消息</h3>
      </div>
      
      <!-- 消息列表 -->
      <div style="flex: 1; overflow-y: auto;">
        <div 
          v-for="item in data.tableData" 
          :key="item.id"
          @click="openChat(item)"
          style="display: flex; padding: 12px 15px; cursor: pointer; transition: background 0.2s; border-bottom: 1px solid #f5f5f5;"
          :style="{ background: selectedUserId === (item.fromId === currentUser.id ? item.toId : item.fromId) ? '#f0f9ff' : 'white' }"
          @mouseenter="$event.currentTarget.style.background = '#f5f5f5'"
          @mouseleave="$event.currentTarget.style.background = selectedUserId === (item.fromId === currentUser.id ? item.toId : item.fromId) ? '#f0f9ff' : 'white'"
        >
          <!-- 头像 -->
          <div style="position: relative; flex-shrink: 0;">
            <el-image 
              style="width: 48px; height: 48px; border-radius: 50%" 
              :src="(item.fromId === currentUser.id ? item.toAvatar : item.fromAvatar) || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
              :preview-src-list="[(item.fromId === currentUser.id ? item.toAvatar : item.fromAvatar)]" 
              preview-teleported
            />
            <el-badge 
              v-if="item.isRead === 0 && item.toId === currentUser.id" 
              is-dot 
              style="position: absolute; top: 0; right: 0;"
            />
          </div>
          
          <!-- 消息内容 -->
          <div style="flex: 1; min-width: 0; margin-left: 12px;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px;">
              <span style="font-size: 15px; color: #333; font-weight: 500;">{{ item.fromId === currentUser.id ? item.toName : item.fromName }}</span>
              <span style="font-size: 12px; color: #999; flex-shrink: 0;">{{ formatTime(item.time) }}</span>
            </div>
            <div style="font-size: 13px; color: #999; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
              {{ item.content }}
            </div>
          </div>
        </div>
        
        <!-- 空状态 -->
        <div v-if="data.tableData.length === 0" style="text-align: center; padding: 40px 20px; color: #999;">
          <el-empty description="暂无消息" :image-size="80" />
        </div>
      </div>
    </div>
    
    <!-- 右侧聊天窗口 -->
    <div style="flex: 1; background: white; border-radius: 10px; overflow: hidden; display: flex; flex-direction: column;">
      <div v-if="data.chatUserId" style="flex: 1; display: flex; flex-direction: column; min-height: 0;">
        <!-- 聊天头部 -->
        <div style="display: flex; align-items: center; padding: 15px 20px; border-bottom: 1px solid #f0f0f0; background: #fafafa; flex-shrink: 0;">
          <el-image 
            style="width: 40px; height: 40px; border-radius: 50%; margin-right: 12px;" 
            :src="data.chatUserAvatar" 
            :preview-src-list="[data.chatUserAvatar]" 
            preview-teleported
          />
          <div>
            <div style="font-size: 16px; font-weight: 500; color: #333;">{{ data.chatUserName }}</div>
          </div>
        </div>
        
        <!-- 消息列表 -->
        <div ref="messageContainer" style="flex: 1; overflow-y: auto; padding: 20px; background: #f5f7fa; min-height: 0;">
          <div v-for="msg in data.chatMessages" :key="msg.id" style="margin-bottom: 16px;">
            <!-- 自己发送的消息 -->
            <div v-if="msg.fromId === currentUser.id" style="display: flex; justify-content: flex-end;">
              <div style="max-width: 70%; display: flex; align-items: flex-end; gap: 10px; flex-direction: row-reverse;">
                <el-image 
                  style="width: 35px; height: 35px; border-radius: 50%; flex-shrink: 0;" 
                  :src="currentUser.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                />
                <div>
                  <div style="background: #0ea5e9; color: white; padding: 10px 15px; border-radius: 10px 10px 0 10px; word-break: break-word;">
                    {{ msg.content }}
                  </div>
                  <div style="font-size: 12px; color: #999; margin-top: 4px; text-align: right;">{{ formatTime(msg.time) }}</div>
                </div>
              </div>
            </div>
            <!-- 对方发送的消息 -->
            <div v-else style="display: flex; justify-content: flex-start;">
              <div style="max-width: 70%; display: flex; align-items: flex-start; gap: 10px;">
                <el-image 
                  style="width: 35px; height: 35px; border-radius: 50%; flex-shrink: 0;" 
                  :src="msg.fromAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                />
                <div>
                  <div style="background: white; color: #333; padding: 10px 15px; border-radius: 10px 10px 10px 0; word-break: break-word; box-shadow: 0 1px 3px rgba(0,0,0,0.1);">
                    {{ msg.content }}
                  </div>
                  <div style="font-size: 12px; color: #999; margin-top: 4px;">{{ formatTime(msg.time) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 输入框 -->
        <div style="padding: 15px 20px; border-top: 1px solid #f0f0f0; background: white; flex-shrink: 0;">
          <el-input 
            v-model="data.inputMessage" 
            type="textarea" 
            :rows="3" 
            placeholder="输入消息... (Ctrl+Enter 发送)" 
            @keydown.ctrl.enter="sendMessage"
            resize="none"
            style="margin-bottom: 10px;"
          />
          <div style="display: flex; justify-content: flex-end;">
            <el-button type="primary" @click="sendMessage" :disabled="!data.inputMessage.trim()">
              发送
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 未选择聊天时的提示 -->
      <div v-else style="flex: 1; display: flex; align-items: center; justify-content: center; color: #999; background: #f5f7fa;">
        <div style="text-align: center;">
          <el-empty description="请选择一个聊天" :image-size="120" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, nextTick, onMounted, onBeforeUnmount} from "vue";
import {ElMessage} from "element-plus";

const messageContainer = ref()
const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  chatUserId: null,
  chatUserName: '',
  chatUserAvatar: '',
  chatMessages: [],
  inputMessage: '',
  tableData: [],
  selectedUserId: null  // 当前选中的用户 ID
})

// 加载聊天列表
const load = () => {
  // 检查用户是否已登录
  if (!currentUser.id) {
    console.warn('用户未登录，跳过消息列表加载')
    data.tableData = []
    return
  }
  
  console.log('开始加载消息列表，当前用户 ID:', currentUser.id)
  
  // 使用新的聊天列表接口，获取与当前用户聊过的所有用户
  request.get('/message/chatList', {
    params: {
      userId: currentUser.id
    }
  }).then(res => {
    console.log('聊天列表响应:', res)
    if (res.code === '200'){
      data.tableData = res.data || []
      console.log('聊天列表数量:', data.tableData.length)
    }else {
      console.error('加载聊天列表失败:', res.msg)
      ElMessage.error(res.msg || '加载聊天列表失败')
      data.tableData = []
    }
  }).catch(error => {
    console.error('加载聊天列表异常:', error)
    let errorMsg = '加载失败'
    
    if (error.response && error.response.data && error.response.data.msg) {
      errorMsg = error.response.data.msg
    } else if (error.message) {
      errorMsg = error.message
    }
    
    ElMessage.error(errorMsg)
    data.tableData = []
  })
}
load()

// 打开聊天
const openChat = (row) => {
  // 确定对方用户 ID（排除当前用户）
  const otherUserId = row.fromId === currentUser.id ? row.toId : row.fromId
  
  data.selectedUserId = otherUserId
  data.chatUserId = otherUserId
  data.chatUserName = row.fromId === currentUser.id ? row.toName : row.fromName
  data.chatUserAvatar = row.fromId === currentUser.id ? row.toAvatar : row.fromAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

  // 获取聊天记录
  loadChatMessages()
  
  // 标记这条消息为已读
  if (row.id && row.isRead === 0) {
    request.put('/message/markRead/' + row.id).then(() => {
      console.log('消息已标记为已读');
      load() // 重新加载消息列表
    }).catch(error => {
      console.error('标记已读失败:', error)
    })
  }
}

// 加载聊天记录
const loadChatMessages = () => {
  if (!data.chatUserId) {
    console.warn('聊天用户 ID 为空，跳过加载')
    return
  }
  
  console.log('当前用户 ID:', currentUser.id)
  console.log('当前用户完整信息:', currentUser)
  console.log('聊天对象 ID:', data.chatUserId)
  console.log('开始加载聊天记录，当前用户:', currentUser.id, '聊天对象:', data.chatUserId)
  
  request.get('/message/selectAll', {
    params: {
      fromId: currentUser.id,
      toId: data.chatUserId
    }
  }).then(res => {
    console.log('聊天记录响应:', res)
    console.log('聊天记录数据:', res.data)
    if (res.code === '200'){
      data.chatMessages = res.data || []
      console.log('聊天记录数量:', data.chatMessages.length)
      console.log('聊天记录详情:', JSON.stringify(data.chatMessages, null, 2))
      nextTick(() => {
        scrollToBottom()
      })
    }else {
      console.error('加载聊天记录失败:', res.msg)
      ElMessage.error(res.msg || '加载聊天记录失败')
      data.chatMessages = []
    }
  }).catch(error => {
    console.error('加载聊天记录异常:', error)
    let errorMsg = '加载聊天记录失败'
    
    if (error.response && error.response.data && error.response.data.msg) {
      errorMsg = error.response.data.msg
    } else if (error.message) {
      errorMsg = error.message
    }
    
    ElMessage.error(errorMsg)
    data.chatMessages = []
  })
}

// 发送消息
const sendMessage = () => {
  if (!data.inputMessage.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  
  // 检查用户信息是否完整
  if (!currentUser.id || !currentUser.name) {
    ElMessage.error('用户信息不完整，请重新登录')
    return
  }
  
  // 检查聊天对象是否存在
  if (!data.chatUserId) {
    ElMessage.error('聊天对象不存在')
    return
  }

  const message = {
    fromId: currentUser.id,
    fromName: currentUser.name,
    fromAvatar: currentUser.avatar,
    toId: data.chatUserId,
    toName: data.chatUserName,
    content: data.inputMessage.trim()
  }
  
  console.log('发送消息:', message)

  request.post('/message/add', message).then(res => {
    console.log('发送消息响应:', res)
    if (res.code === '200') {
      data.inputMessage = ''
      loadChatMessages()
    } else {
      console.error('发送消息失败:', res.msg)
      ElMessage.error(res.msg || '发送消息失败')
    }
  }).catch(error => {
    console.error('发送消息异常:', error)
    let errorMsg = '发送消息失败'
    
    if (error.response && error.response.data && error.response.data.msg) {
      errorMsg = error.response.data.msg
    } else if (error.message) {
      errorMsg = error.message
    }
    
    ElMessage.error(errorMsg)
  })
}

// 滚动到底部
const scrollToBottom = () => {
  if (messageContainer.value) {
    messageContainer.value.scrollTop = messageContainer.value.scrollHeight
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  // 今天只显示时分
  if (diff < 24 * 60 * 60 * 1000) {
    return date.toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  }
  
  // 其他日期显示月 - 日
  return date.toLocaleDateString('zh-CN', {
    month: '2-digit',
    day: '2-digit'
  })
}

// 关闭聊天
const closeChat = () => {
  data.chatMessages = []
  data.chatUserId = null
  data.chatUserName = ''
  data.chatUserAvatar = ''
  data.inputMessage = ''
  data.selectedUserId = null
  load()
}

// 定时刷新消息
let refreshTimer
onMounted(() => {
  console.log('组件已挂载，启动定时刷新')
  
  // 检查是否有从其他页面传来的聊天对象
  const chatTarget = sessionStorage.getItem('chat-target');
  if (chatTarget) {
    try {
      const target = JSON.parse(chatTarget);
      console.log('从 sessionStorage 获取到聊天对象:', target);
      
      // 打开与该作者的聊天
      data.selectedUserId = target.userId;
      data.chatUserId = target.userId;
      data.chatUserName = target.userName;
      data.chatUserAvatar = target.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
      
      // 加载聊天记录
      loadChatMessages();
      
      // 清除 sessionStorage 中的临时数据
      sessionStorage.removeItem('chat-target');
    } catch (error) {
      console.error('解析聊天对象失败:', error);
    }
  }
  
  refreshTimer = setInterval(() => {
    if (data.chatUserId) {
      // 聊天窗口打开时，只加载聊天记录
      loadChatMessages()
    } else {
      // 聊天窗口关闭时，加载消息列表
      load()
    }
  }, 5000) // 每 5 秒刷新一次
})

// 组件卸载时清除定时器
onBeforeUnmount(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
    console.log('定时器已清除')
  }
})
</script>
