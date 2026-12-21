<template>
  <div class="chat-container">
    <!-- 左侧在线用户列表 -->
    <div class="sidebar">
      <div class="online-users-panel">
        <div class="panel-header">
          <el-icon><User /></el-icon>
          <span>在线用户</span>
          <el-tag size="small" type="success">{{ chatStore.onlineUsers.length }}</el-tag>
        </div>

        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索用户..."
            prefix-icon="Search"
            size="small"
            clearable
          />
        </div>

        <div class="user-list">
          <div
            v-for="user in filteredOnlineUsers"
            :key="user.id"
            class="user-item"
            :class="{ 'is-current': user.id === chatStore.currentChatUserId }"
            @click="handleSelectUser(user)"
          >
            <el-avatar
              :src="user.avatar"
              :icon="user.avatar ? undefined : User"
              size="32"
              style="background: #409eff; margin-right: 8px"
            />
            <div class="user-info">
              <span class="user-name">{{ user.name }}</span>
            </div>
            <!-- 红点提示 -->
            <el-badge
              v-if="chatStore.getUserUnreadCount(user.id) > 0"
              :value="chatStore.getUserUnreadCount(user.id)"
              :max="99"
              style="margin-left: auto"
            />
            <el-icon
              v-if="user.id === chatStore.currentChatUserId"
              color="#67c23a"
              style="margin-left: 4px"
              ><Check
            /></el-icon>
          </div>
          <el-empty
            v-if="filteredOnlineUsers.length === 0"
            :description="searchKeyword ? '未找到匹配的用户' : '暂无在线用户'"
            :image-size="60"
          />
        </div>
      </div>
    </div>

    <!-- 聊天主区域 -->
    <div class="chat-main">
      <div class="chat-header">
        <div class="lawyer-info">
          <el-avatar
            :src="chatStore.currentChatUser.avatar || userInfo.avatar"
            size="50"
            :icon="User"
          />
          <div class="lawyer-details">
            <div class="lawyer-name">{{ chatStore.currentChatUserName }}</div>
            <div class="lawyer-status">
              <el-tag
                v-if="chatStore.isOnline && chatStore.currentChatUserId"
                size="small"
                type="success"
                effect="plain"
                >在线</el-tag
              >
              <el-tag v-else size="small" type="info" effect="plain">离线</el-tag>
            </div>
          </div>
        </div>
        <div class="header-actions">
          <el-button @click="router.back()" icon="ArrowLeft">返回</el-button>
        </div>
      </div>

      <div class="message-list" ref="messageListRef">
        <!-- 欢迎提示：未选择对象时显示 -->
        <div v-if="!chatStore.currentChatUserId" class="welcome-message">
          <el-result icon="info" title="请选择聊天对象" sub-title="点击左侧列表开始咨询">
            <template #extra>
              <div v-if="hasUnreadMessages" class="unread-tip">
                <el-tag type="danger">您有新消息，请注意查看左侧列表</el-tag>
              </div>
            </template>
          </el-result>
        </div>

        <!-- 消息列表 -->
        <div
          v-for="message in chatStore.currentMessageList"
          :key="message.id"
          class="message-item"
          :class="{
            'my-message': message.sender === 'me',
            'lawyer-message': message.sender !== 'me',
          }"
        >
          <div class="message-avatar">
            <el-avatar
              v-if="message.sender !== 'me'"
              :src="chatStore.currentChatUser.avatar"
              :icon="User"
              size="40"
            />
            <el-avatar
              v-else
              :src="userInfo.avatar"
              :icon="User"
              size="40"
              style="background: #409eff"
            />
          </div>
          <div class="message-content">
            <div class="message-sender">
              {{ message.sender === 'me' ? userInfo.name : message.fromName }}
            </div>
            <div class="message-bubble">
              <template v-if="message.content.startsWith('[图片]')">
                <div class="message-image">
                  <img
                    :src="message.content.replace('[图片]', '')"
                    @click="handleViewImage(message.content.replace('[图片]', ''))"
                    class="chat-image"
                  />
                  <div class="image-actions">
                    <el-button
                      size="small"
                      @click.stop="handleDownloadImage(message.content.replace('[图片]', ''))"
                    >
                      <el-icon><Download /></el-icon>
                      下载
                    </el-button>
                  </div>
                </div>
              </template>
              <template v-else>
                {{ message.content }}
              </template>
            </div>
            <div class="message-time">{{ formatTime(message.time) }}</div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <div class="input-wrapper">
          <div class="input-toolbar">
            <SpeakToText @text-change="handleSpeechTextChange" />
            <el-upload
              class="image-upload-btn"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleImageUpload"
              accept="image/*"
            >
              <el-button size="small" type="primary" :disabled="isInputDisabled">
                <el-icon><Picture /></el-icon>
                发送图片
              </el-button>
            </el-upload>
            <el-tag size="small" type="info">Enter 发送</el-tag>
          </div>

          <el-input
            v-model="inputMessage"
            placeholder="请输入消息..."
            type="textarea"
            :rows="3"
            resize="none"
            :disabled="isInputDisabled"
            @keydown.enter.exact.prevent="handleSend"
          />

          <div class="input-controls">
            <div class="control-buttons">
              <el-button
                v-if="!chatStore.isOnline"
                @click="chatStore.initWebSocket"
                icon="VideoPlay"
                type="primary"
                >上线</el-button
              >
              <el-button v-else @click="handleGoOffline" icon="VideoPause" type="danger"
                >下线</el-button
              >
              <el-button
                @click="handleClearMessages"
                :disabled="!chatStore.currentMessageList.length"
                icon="Delete"
                >清空记录</el-button
              >
            </div>

            <el-button
              type="primary"
              @click="handleSend"
              :loading="sending"
              :disabled="!canSendMessage"
              icon="Promotion"
            >
              发送
            </el-button>
          </div>

          <div
            v-if="!chatStore.isOnline"
            class="offline-tip"
            style="margin-top: 8px; text-align: center"
          >
            <el-tag type="warning" size="small">请先点击「上线」</el-tag>
          </div>
          <div
            v-else-if="!chatStore.currentChatUserId"
            class="offline-tip"
            style="margin-top: 8px; text-align: center"
          >
            <el-tag type="warning" size="small">请先在左侧选择聊天对象</el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 图片预览对话框（移到外部，确保全局可用） -->
  <el-dialog v-model="imageDialogVisible" title="图片预览" width="80%" center>
    <div class="image-preview">
      <img :src="previewImageUrl" class="preview-image" />
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { useChatStore } from '@/stores/chat'
import { useUserStore } from '@/stores/user'
import { uploadFile } from '@/api/upload'
import SpeakToText from '@/components/speakToText.vue'

const router = useRouter()
const chatStore = useChatStore()
const userStore = useUserStore()

// 本地状态
const userInfo = computed(() => userStore.userInfo || {})
const inputMessage = ref('')
const sending = ref(false)
const searchKeyword = ref('')
const messageListRef = ref(null)

// 图片预览
const imageDialogVisible = ref(false)
const previewImageUrl = ref('')

// 处理图片上传
const handleImageUpload = async (file) => {
  if (!chatStore.isOnline || !chatStore.currentChatUserId) {
    ElMessage.warning('请先上线并选择聊天对象')
    return
  }

  try {
    // 上传图片
    const result = await uploadFile(file.raw)
    const imageUrl = result.data

    // 发送图片消息
    const success = chatStore.sendMessage(`[图片]${imageUrl}`)
    if (success) {
      ElMessage.success('图片发送成功')
    }
  } catch (error) {
    console.error('图片上传失败:', error)
    ElMessage.error('图片上传失败，请重试')
  }
}

// 查看图片
const handleViewImage = (url) => {
  previewImageUrl.value = url
  imageDialogVisible.value = true
}

// 下载图片
const handleDownloadImage = (url) => {
  const link = document.createElement('a')
  link.href = url
  link.download = `image_${Date.now()}.jpg`
  link.click()
}

// 计算是否有未读消息（用于欢迎页提示）
const hasUnreadMessages = computed(() => {
  return Object.values(chatStore.unreadCounts).some((count) => count > 0)
})

// 计算属性
const filteredOnlineUsers = computed(() => {
  if (!searchKeyword.value) return chatStore.onlineUsers
  return chatStore.onlineUsers.filter((u) =>
    u.name.toLowerCase().includes(searchKeyword.value.toLowerCase()),
  )
})

// 输入框禁用逻辑
const isInputDisabled = computed(() => {
  return !chatStore.isOnline || !chatStore.currentChatUserId
})

// 发送按钮禁用逻辑
const canSendMessage = computed(() => {
  return chatStore.isOnline && chatStore.currentChatUserId && inputMessage.value.trim()
})

// 方法
const formatTime = (ts) => {
  const d = new Date(ts)
  return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}

const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const handleSelectUser = (user) => {
  if (!chatStore.isOnline) {
    ElMessage.warning('请先上线')
    return
  }
  chatStore.selectUser(user.id)
  ElMessage.success(`正在与 ${user.name} 聊天`)
  // 选中后强制滚动到底部
  setTimeout(() => {
    scrollToBottom()
  }, 50)
}

const handleSend = async () => {
  if (!inputMessage.value.trim()) return

  sending.value = true
  const success = chatStore.sendMessage(inputMessage.value)
  if (success) {
    inputMessage.value = ''
    await scrollToBottom()
  }
  sending.value = false
}

const handleGoOffline = () => {
  ElMessageBox.confirm('确定要下线吗？下线后将无法接收消息', '提示', {
    type: 'warning',
  })
    .then(() => {
      chatStore.goOffline()
    })
    .catch(() => {})
}

const handleClearMessages = () => {
  ElMessageBox.confirm('确定清空聊天记录？', '提示', { type: 'warning' })
    .then(() => {
      chatStore.clearCurrentMessages()
      ElMessage.success('已清空')
    })
    .catch(() => {})
}

// 处理语音识别结果
const handleSpeechTextChange = (text) => {
  inputMessage.value = text
}

// 监听消息变化，自动滚动
watch(
  () => chatStore.currentMessageList.length,
  () => {
    // 只有当前选中了用户，且在聊天页面时才自动滚动
    if (chatStore.currentChatUserId) {
      scrollToBottom()
    }
  },
)

// 【关键逻辑】每次挂载组件时
onMounted(() => {
  // 1. 重置选中状态，让用户重新选
  chatStore.resetCurrentChat()

  // 2. 确保连接是活的
  if (!chatStore.isOnline && sessionStorage.getItem('token')) {
    chatStore.initWebSocket()
  }
})
</script>

<style scoped>
/* 样式保持不变，增加一个小提示的样式 */
.chat-container {
  display: flex;
  height: calc(100vh - 60px);
  max-width: 1200px;
  margin: 0 auto;
  background: #f5f7fa;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.sidebar {
  width: 280px;
  min-width: 280px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  padding: 16px;
  display: block;
}
.online-users-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.panel-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 12px;
}
.search-box {
  margin-bottom: 12px;
}
.user-list {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.user-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  background: #f5f7fa;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
}
.user-item:hover {
  background: #ecf5ff;
}
.user-item.is-current {
  background: #f0f9ff;
  border: 1px solid #409eff;
}
.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  margin-left: 8px;
}
.user-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.lawyer-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.lawyer-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.lawyer-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.lawyer-status {
  font-size: 12px;
  color: #67c23a;
}
.header-actions {
  display: flex;
  gap: 8px;
}
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: #f5f7fa;
}
.welcome-message {
  display: flex;
  justify-content: center;
  align-items: center;
  flex: 1;
  padding: 40px;
}
.unread-tip {
  margin-top: 10px;
}
.message-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.my-message {
  flex-direction: row-reverse;
}
.my-message .message-content {
  align-items: flex-end;
}
.lawyer-message .message-content {
  align-items: flex-start;
}
.message-avatar {
  flex-shrink: 0;
}
.message-content {
  display: flex;
  flex-direction: column;
  max-width: 60%;
}
.message-sender {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}
.message-bubble {
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.6;
  word-wrap: break-word;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}
.lawyer-message .message-bubble {
  background: #fff;
  color: #333;
  border-top-left-radius: 0;
}
.my-message .message-bubble {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
  border-top-right-radius: 0;
}
.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}
.input-area {
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}
.input-wrapper {
  position: relative;
}
.input-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  gap: 10px;
}

.image-upload-btn {
  margin-right: auto;
}

.message-image {
  position: relative;
  display: inline-block;
  max-width: 200px;
  max-height: 200px;
  cursor: pointer;
}

.chat-image {
  max-width: 100%;
  max-height: 100%;
  border-radius: 4px;
  transition: transform 0.3s;
}

.chat-image:hover {
  transform: scale(1.05);
}

.image-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  padding: 4px;
  display: flex;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.message-image:hover .image-actions {
  opacity: 1;
}

.image-preview {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.preview-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}

.chat-image {
  cursor: pointer;
  transition: transform 0.3s;
}

.chat-image:hover {
  transform: scale(1.05);
}
.input-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-bottom: 8px;
}
.control-buttons {
  display: flex;
  gap: 8px;
}
.message-list::-webkit-scrollbar,
.user-list::-webkit-scrollbar {
  width: 6px;
}
.message-list::-webkit-scrollbar-track,
.user-list::-webkit-scrollbar-track {
  background: #f1f1f1;
}
.message-list::-webkit-scrollbar-thumb,
.user-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}
</style>
