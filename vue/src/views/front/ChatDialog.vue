<template>
  <el-dialog v-model="visible" :title="'与 ' + targetUserName + ' 聊天'" width="600px" @close="closeChat">
    <div style="height: 400px; display: flex; flex-direction: column;">
      <!-- 消息列表 -->
      <div ref="messageContainer" style="flex: 1; overflow-y: auto; padding: 10px; background: #f5f5f5; border-radius: 5px; margin-bottom: 10px;">
        <div v-for="msg in chatMessages" :key="msg.id" style="margin-bottom: 10px;">
          <div v-if="msg.fromId === currentUser.id" style="display: flex; justify-content: flex-end;">
            <div style="max-width: 70%; display: flex; align-items: flex-end; gap: 10px;">
              <div style="background: #0ea5e9; color: white; padding: 10px 15px; border-radius: 10px 10px 0 10px;">
                {{ msg.content }}
              </div>
              <div style="font-size: 12px; color: #999; margin-bottom: 2px;">{{ formatTime(msg.time) }}</div>
            </div>
          </div>
          <div v-else style="display: flex; justify-content: flex-start;">
            <div style="max-width: 70%; display: flex; align-items: flex-start; gap: 10px;">
              <el-image style="width: 35px; height: 35px; border-radius: 50%;" :src="msg.fromAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"></el-image>
              <div style="display: flex; flex-direction: column; gap: 2px;">
                <div style="font-size: 12px; color: #666;">{{ msg.fromName }}</div>
                <div style="background: white; color: #333; padding: 10px 15px; border-radius: 10px 10px 10px 0;">
                  {{ msg.content }}
                </div>
              </div>
              <div style="font-size: 12px; color: #999; margin-top: 15px;">{{ formatTime(msg.time) }}</div>
            </div>
          </div>
        </div>
        <div v-if="chatMessages.length === 0" style="text-align: center; color: #999; padding: 20px;">
          暂无消息，开始聊天吧！
        </div>
      </div>

      <!-- 输入框 -->
      <div style="display: flex; gap: 10px;">
        <el-input v-model="inputMessage" type="textarea" :rows="3" placeholder="输入消息..." @keydown.ctrl.enter="sendMessage"></el-input>
      </div>
      <div style="display: flex; justify-content: flex-end; margin-top: 10px;">
        <el-button type="primary" @click="sendMessage">发送 (Ctrl+Enter)</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, nextTick, watch } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const props = defineProps({
  visible: Boolean,
  targetUserId: Number,
  targetUserName: String,
  targetUserAvatar: String
})

const emit = defineEmits(['update:visible'])

const messageContainer = ref()
const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

const chatMessages = ref([])
const inputMessage = ref('')

const visible = ref(false)

watch(() => props.visible, (newVal) => {
  visible.value = newVal
  if (newVal && props.targetUserId) {
    loadChatMessages()
  }
})

watch(visible, (newVal) => {
  emit('update:visible', newVal)
})

// 加载聊天记录
const loadChatMessages = () => {
  request.get('/message/selectAll', {
    params: {
      fromId: currentUser.id,
      toId: props.targetUserId
    }
  }).then(res => {
    if (res.code === '200'){
      chatMessages.value = res.data || []
      nextTick(() => {
        scrollToBottom()
      })
    }else {
      ElMessage.error(res.msg)
    }
  })
}

// 发送消息
const sendMessage = () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }

  const message = {
    fromId: currentUser.id,
    fromName: currentUser.name,
    fromAvatar: currentUser.avatar,
    toId: props.targetUserId,
    toName: props.targetUserName,
    content: inputMessage.value.trim()
  }

  request.post('/message/add', message).then(res => {
    if (res.code === '200') {
      inputMessage.value = ''
      loadChatMessages()
    } else {
      ElMessage.error(res.msg)
    }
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
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 关闭聊天
const closeChat = () => {
  chatMessages.value = []
  inputMessage.value = ''
}
</script>
