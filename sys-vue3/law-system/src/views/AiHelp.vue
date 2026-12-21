<template>
  <div v-if="!userId" class="user-not-logged-in">
    <el-alert title="您尚未登录，聊天记录可能无法保存" type="warning" :closable="false" show-icon />
  </div>

  <div class="ai-chat-container">
    <!-- AI 法律助手聊天窗口顶部 -->
    <div class="chat-header">
      <h2>AI 法律助手</h2>
      <p>智能法律咨询，为您提供专业法律建议</p>
      <div class="header-actions">
        <el-button size="small" @click="clearHistory" :disabled="messageList.length === 0">
          <el-icon><Delete /></el-icon>
          清空记录
        </el-button>
      </div>
    </div>

    <div class="chat-main">
      <div class="message-list" ref="messageListRef">
        <div
          v-for="(message, index) in messageList"
          :key="index"
          :class="['message-item', message.role === 'user' ? 'message-user' : 'message-ai']"
        >
          <div class="message-avatar">
            <el-avatar
              v-if="message.role === 'user'"
              :icon="UserFilled"
              size="40"
              style="background: #409eff"
            />
            <el-avatar v-else :icon="ChatDotRound" size="40" style="background: #67c23a" />
          </div>
          <div class="message-content">
            <div class="message-bubble">
              <span v-html="message.content"></span>
              <span v-if="message.isStreaming" class="cursor-blink">|</span>
            </div>
            <div class="message-time">{{ message.time }}</div>
          </div>
        </div>

        <div v-if="loading && !currentAIMessage" class="message-item message-ai">
          <div class="message-avatar">
            <el-avatar :icon="ChatDotRound" size="40" style="background: #67c23a" />
          </div>
          <div class="message-content">
            <div class="message-bubble loading-bubble">
              <el-skeleton animated :rows="2" />
            </div>
          </div>
        </div>

        <div v-if="messageList.length === 0 && !loading" class="empty-state">
          <el-empty description="还没有消息，开始和 AI 助手对话吧～">
            <el-button type="primary" @click="sendSampleQuestion">试试问我</el-button>
          </el-empty>
        </div>
      </div>

      <div class="input-area">
        <div class="input-box">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="请输入您的法律问题，例如：'上海师范大学相关的劳动纠纷怎么处理？'"
            @keydown.enter.exact="handleSendMessage"
            :disabled="loading"
          />
          <div class="input-actions">
            <el-button
              type="primary"
              size="large"
              @click="handleSendMessage"
              :loading="loading"
              :disabled="!inputMessage.trim()"
            >
              <el-icon><Promotion /></el-icon>
              发送
            </el-button>
          </div>
        </div>
        <div class="input-tips">
          <SpeakToText @text-change="handleSpeechTextChange" />
          <el-button
            type="primary"
            size="small"
            @click="openImageAnalysisDialog"
            style="margin-right: 20px"
          >
            <el-icon><Picture /></el-icon>
            分析图片
          </el-button>
          <el-button
            :type="voiceBroadcastEnabled ? 'success' : 'primary'"
            size="small"
            @click="toggleVoiceBroadcast"
            style="margin-right: 20px"
          >
            <el-icon><Bell /></el-icon>
            {{ voiceBroadcastEnabled ? '语音播报已开启' : '语音播报' }}
          </el-button>
          <span>温馨提示：AI 回答仅供参考，不构成正式法律意见</span>
        </div>
      </div>
    </div>
  </div>

  <!-- 图片分析弹框 -->
  <el-dialog v-model="imageAnalysisDialogVisible" title="图片分析" width="600px">
    <div class="image-analysis-content">
      <el-upload
        class="image-uploader"
        :auto-upload="false"
        :file-list="uploadedImages"
        :on-change="handleImageChange"
        :on-remove="handleImageRemove"
        :multiple="true"
        :limit="3"
        accept="image/*"
        list-type="picture-card"
      >
        <template #default>
          <el-icon><Plus /></el-icon>
        </template>
        <template #file="{ file }">
          <img :src="file.url" class="uploaded-image" />
          <div class="image-actions">
            <span class="image-action-btn" @click="handlePictureCardPreview(file)">
              <el-icon><ZoomIn /></el-icon>
            </span>
          </div>
        </template>
        <template #tip>
          <div class="el-upload__tip">最多上传3张图片</div>
        </template>
      </el-upload>

      <div class="analysis-request">
        <el-input
          v-model="analysisRequest"
          type="textarea"
          :rows="2"
          placeholder="请输入分析要求"
        />
      </div>
    </div>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="imageAnalysisDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="analyzeImage" :loading="analyzing"> 开始分析 </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import ragApi from '@/api/rag'
import { uploadFile } from '@/api/upload'
import SpeakToText from '@/components/speakToText.vue'

const userStore = useUserStore()
const userId = computed(() => userStore.userInfo.id)
const messageList = ref([])
const inputMessage = ref('')
const loading = ref(false)
const messageListRef = ref(null)
const currentAIMessage = ref(null)

// 图片分析
const imageAnalysisDialogVisible = ref(false)
const uploadedImages = ref([])
const analysisRequest = ref('请分析一下这张图片的内容')
const analyzing = ref(false)

// 语音播报
const voiceBroadcastEnabled = ref(false)

const sampleQuestions = [
  '上海师范大学相关的劳动纠纷怎么处理？',
  '劳动合同到期不续签有补偿吗？',
  '遇到欠薪应该如何维权？',
  '工伤认定流程是怎样的？',
]

const getCurrentTime = () => {
  const now = new Date()
  return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
}

const getStorageKey = () => `ai_chat_history_${userId.value || 'guest'}`

const saveToLocalStorage = () => {
  try {
    sessionStorage.setItem(
      getStorageKey(),
      JSON.stringify(messageList.value.filter((msg) => !msg.isStreaming)),
    )
  } catch (e) {
    console.error('保存聊天记录失败:', e)
  }
}

const loadFromLocalStorage = () => {
  try {
    const stored = sessionStorage.getItem(getStorageKey())
    if (stored) {
      messageList.value = JSON.parse(stored)
      return messageList.value.length > 0
    }
  } catch (e) {
    console.error('加载聊天记录失败:', e)
  }
  return false
}

const addMessage = (content, role, isStreaming = false) => {
  const msg = { content, role, time: getCurrentTime(), isStreaming }
  messageList.value.push(msg)
  saveToLocalStorage()
  return msg
}

const scrollToBottom = async () => {
  await nextTick()
  messageListRef.value?.scrollTo(0, messageListRef.value.scrollHeight)
}

const sendSampleQuestion = () => {
  inputMessage.value = sampleQuestions[Math.floor(Math.random() * sampleQuestions.length)]
}

// 清空聊天记录
const clearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有聊天记录吗？此操作不可恢复。', '提示', {
      type: 'warning',
    })
    await ragApi.deleteChat(userId.value || 0)
    messageList.value = []
    sessionStorage.removeItem(getStorageKey())
    ElMessage.success('已清空聊天记录')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('清空失败:', e)
      ElMessage.error('清空聊天记录失败')
    }
  }
}

const handleStreamResponse = async (userMessage) => {
  try {
    const recentAnalysis = messageList.value
      .slice()
      .reverse()
      .find(
        (msg) =>
          msg.role === 'ai' &&
          messageList.value[messageList.value.indexOf(msg) - 1]?.content?.includes('分析图片：'),
      )
    const requestBody = {
      lawyerId: '0',
      memoryId: userId.value || 0,
      message: userMessage + (recentAnalysis ? `\n[图片分析结果]：${recentAnalysis.content}` : ''),
    }

    const response = await fetch('/api/v1/ai/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', token: sessionStorage.getItem('token') || '' },
      body: JSON.stringify(requestBody),
    })

    if (!response.ok) {
      // 处理401错误，跳转到登录页
      if (response.status === 401) {
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('isLawyer')
        const currentPath = window.location.pathname + window.location.search
        window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}&needLogin=1`
        return
      }
      throw new Error(`HTTP ${response.status}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let aiContent = ''
    currentAIMessage.value = addMessage('', 'ai', true)
    await scrollToBottom()

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      aiContent += decoder.decode(value, { stream: true })
      currentAIMessage.value.content = aiContent
      await scrollToBottom()
    }

    currentAIMessage.value.isStreaming = false
    saveToLocalStorage()

    // 语音播报
    if (voiceBroadcastEnabled.value) {
      synthesizeSpeech(currentAIMessage.value.content)
    }

    currentAIMessage.value = null
  } catch (e) {
    console.error('对话异常:', e)
    ElMessage.error('网络异常，请稍后再试')
    if (currentAIMessage.value) {
      currentAIMessage.value.content = '抱歉，网络连接失败，请稍后再试'
      currentAIMessage.value.isStreaming = false
      saveToLocalStorage()
      currentAIMessage.value = null
    }
  } finally {
    loading.value = false
  }
}

const handleSendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message) return ElMessage.warning('请输入内容')
  addMessage(message, 'user')
  inputMessage.value = ''
  loading.value = true
  await scrollToBottom()
  await handleStreamResponse(message)
  await scrollToBottom()
}

const openImageAnalysisDialog = () => {
  uploadedImages.value = []
  analysisRequest.value = '请分析一下这张图片的内容'
  imageAnalysisDialogVisible.value = true
}

const handleImageChange = (file, fileList) => {
  uploadedImages.value = fileList
}

const handleImageRemove = (uploadFile, fileList) => {
  uploadedImages.value = fileList
}

const handlePictureCardPreview = (file) => {
  console.log('预览图片:', file)
}

const handleSpeechTextChange = (text) => {
  inputMessage.value = text
}

// 切换语音播报状态
const toggleVoiceBroadcast = () => {
  voiceBroadcastEnabled.value = !voiceBroadcastEnabled.value
  ElMessage.success(
    voiceBroadcastEnabled.value ? '语音播报已开启，收到回复后将自动播报' : '语音播报已关闭',
  )
}

// 语音合成
const synthesizeSpeech = async (text) => {
  try {
    const response = await fetch(`/api/v1/ai/text-to-speech?text=${encodeURIComponent(text)}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        token: sessionStorage.getItem('token') || '',
      },
    })

    if (!response.ok) throw new Error(`请求失败: ${response.status}`)

    const blob = await response.blob()
    if (blob.size === 0) throw new Error('音频数据为空')

    const audioUrl = URL.createObjectURL(blob)
    const audio = new Audio(audioUrl)
    audio.play()

    // 播放完成后释放URL
    audio.onended = () => {
      URL.revokeObjectURL(audioUrl)
    }
  } catch (e) {
    console.error('语音合成失败:', e)
  }
}

const analyzeImage = async () => {
  if (uploadedImages.value.length === 0) return ElMessage.warning('请上传至少一张图片')
  analyzing.value = true

  try {
    const uploadResults = await Promise.all(
      uploadedImages.value.map((file) => uploadFile(file.raw)),
    )
    const imageUrls = uploadResults.map((r) => r.data)
    // 构建包含图片的消息内容
    let messageContent = `分析图片：${analysisRequest.value}`
    // 添加图片标签
    imageUrls.forEach((url) => {
      messageContent += `<br><img src="${url}" style="max-width: 300px; max-height: 300px; margin: 10px 0;">`
    })
    addMessage(messageContent, 'user')
    await scrollToBottom()

    const response = await fetch('/api/v1/ai/analyze-image', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', token: sessionStorage.getItem('token') || '' },
      body: JSON.stringify({
        memoryId: userId.value || 0,
        imageUrl: imageUrls.join(','),
        message: analysisRequest.value,
      }),
    })

    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let aiContent = ''
    currentAIMessage.value = addMessage('', 'ai', true)
    await scrollToBottom()

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      aiContent += decoder.decode(value, { stream: true })
      currentAIMessage.value.content = aiContent
      await scrollToBottom()
    }

    currentAIMessage.value.isStreaming = false
    saveToLocalStorage()

    // 语音播报
    if (voiceBroadcastEnabled.value) {
      synthesizeSpeech(currentAIMessage.value.content)
    }

    currentAIMessage.value = null
    imageAnalysisDialogVisible.value = false
  } catch (e) {
    console.error('图片分析异常:', e)
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    analyzing.value = false
  }
}

onMounted(async () => {
  if (!loadFromLocalStorage())
    addMessage('您好！我是 AI 法律助手，有什么法律问题可以帮助您？', 'ai')
  await scrollToBottom()
})

onBeforeUnmount(saveToLocalStorage)
</script>

<style scoped>
.ai-chat-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
}

.chat-header {
  text-align: center;
  padding: 20px 0;
  border-bottom: 2px solid #e4e7ed;
  margin-bottom: 20px;
  position: relative;
}

.chat-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #333;
}

.chat-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.header-actions {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
}

.message-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 20px;
  gap: 12px;
}

.message-user {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
}

.message-user .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  background: #fff;
  color: #333;
  font-size: 14px;
  line-height: 1.6;
  word-wrap: break-word;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  white-space: pre-wrap;
}

.message-bubble img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 10px 0;
}

.message-user .message-bubble {
  background: #409eff;
  color: #fff;
}

.loading-bubble {
  min-width: 200px;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 6px;
  padding: 0 4px;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.input-area {
  border-top: 1px solid #e4e7ed;
  padding: 20px;
  background: #fff;
}

.input-box {
  position: relative;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.input-tips {
  text-align: center;
  margin-top: 8px;
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  padding-left: 20px;
}

.image-uploader .el-upload-list__item {
  width: 100px;
  height: 100px;
  position: relative;
  overflow: hidden;
}

.image-uploader .el-upload-list__item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-actions {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  opacity: 0;
  transition: opacity 0.3s;
}

.el-upload-list__item:hover .image-actions {
  opacity: 1;
}

.image-action-btn {
  color: white;
  cursor: pointer;
  padding: 10px;
  font-size: 16px;
}

.image-analysis-content {
  padding: 20px 0;
}

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.analysis-request {
  margin-top: 20px;
}

.cursor-blink {
  animation: blink 1s infinite;
  color: #409eff;
  font-weight: bold;
}

@keyframes blink {
  0%,
  50% {
    opacity: 1;
  }
  51%,
  100% {
    opacity: 0;
  }
}

.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-track {
  background: #f1f1f1;
}
</style>
