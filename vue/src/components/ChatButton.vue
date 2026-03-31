<template>
  <el-button
    type="primary"
    size="small"
    @click="openChat"
    :icon="ChatDotRound"
  >
    私信
  </el-button>

  <ChatDialog
    v-model:visible="chatVisible"
    :target-user-id="userId"
    :target-user-name="userName"
    :target-user-avatar="userAvatar"
  />
</template>

<script setup>
import { ref } from "vue";
import { ChatDotRound } from "@element-plus/icons-vue";
import ChatDialog from "@/views/front/ChatDialog.vue";

const props = defineProps({
  userId: Number,
  userName: String,
  userAvatar: String
})

const chatVisible = ref(false)

const openChat = () => {
  if (!props.userId) {
    return
  }
  chatVisible.value = true
}
</script>
