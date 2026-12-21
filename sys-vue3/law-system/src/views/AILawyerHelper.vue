<template>
  <div class="ai-lawyer-helper">
    <div class="container">
      <div class="header">
        <h1>律师AI助手</h1>
        <el-button type="default" @click="goBack">返回</el-button>
      </div>
      <div class="content">
        <!-- 左侧聊天对象列表 -->
        <div class="chat-list">
          <h3>聊天对象</h3>
          <div
            v-for="item in chatList"
            :key="item.lawyerId"
            class="chat-item"
            :class="{ active: selectedLawyerId === item.lawyerId }"
            @click="selectLawyer(item)"
          >
            <el-avatar :src="item.avatarUrl" size="40" />
            <div class="chat-item-info">
              <div class="lawyer-name">{{ item.lawyerName || '律师' }}</div>
            </div>
          </div>
        </div>

        <!-- 右侧聊天区域 -->
        <div class="chat-main">
          <div class="info-card" v-if="selectedLawyer">
            <div class="info-header">
              <el-avatar
                v-if="selectedLawyer.avatarUrl"
                :src="selectedLawyer.avatarUrl"
                size="60"
              />
              <div class="info-details">
                <h2>{{ selectedLawyer.lawyerName || '律师' }}的AI助手</h2>
              </div>
            </div>
          </div>
          <div class="info-card" v-else>
            <div class="info-header">
              <div class="info-details">
                <h2>请选择咨询的律师</h2>
                <p style="color: #666; margin-top: 10px">从左侧列表中选择一位律师开始咨询</p>
              </div>
            </div>
          </div>
          <div class="chat-container">
            <div class="chat-area">
              <div class="message-list" ref="messageListRef">
                <div
                  v-for="(msg, index) in currentMessages"
                  :key="index"
                  class="message-item"
                  :class="msg.type"
                >
                  <div class="message-content">
                    <span v-html="msg.content"></span>
                  </div>
                </div>
                <div v-if="currentMessages.length === 0" class="empty-message">
                  您好！我是{{
                    selectedLawyer?.lawyerName || '律师'
                  }}的AI助手，有什么法律问题可以帮助您？
                </div>
              </div>
              <div class="input-area">
                <div class="input-box">
                  <el-input
                    v-model="inputMessage"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入您的法律问题..."
                    @keydown.enter.exact="sendMessage"
                    :disabled="!selectedLawyer || isLoading"
                  />
                  <div class="input-tips">
                    <SpeakToText @text-change="handleSpeechTextChange" />
                    <el-button
                      type="primary"
                      size="small"
                      @click="openImageAnalysisDialog"
                      :disabled="!selectedLawyer || isLoading"
                      style="margin-right: 20px"
                    >
                      <el-icon><Picture /></el-icon>
                      分析图片
                    </el-button>
                    <span>温馨提示：AI 回答仅供参考，不构成正式法律意见</span>
                  </div>
                </div>
                <div class="input-actions">
                  <el-button
                    type="danger"
                    size="small"
                    @click="clearChat"
                    :disabled="!selectedLawyer || isLoading"
                    >清空记录</el-button
                  >
                  <el-button
                    type="primary"
                    @click="sendMessage"
                    :disabled="!selectedLawyer || isLoading"
                    >{{ isLoading ? '发送中...' : '发送' }}</el-button
                  >
                </div>
              </div>
            </div>
          </div>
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
import { ref, onMounted, computed, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user.js'
import ragApi from '../api/rag.js'
import { uploadFile } from '../api/upload.js'
import SpeakToText from '@/components/speakToText.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const inputMessage = ref('')
const isLoading = ref(false)

// 图片分析
const imageAnalysisDialogVisible = ref(false)
const uploadedImages = ref([])
const analysisRequest = ref('请分析一下这张图片的内容')
const analyzing = ref(false)

// 聊天对象列表
const chatList = ref([])
// 当前选中的律师ID
const selectedLawyerId = ref('')
// 聊天记录
const messageStore = ref({})
// 聊天会话ID存储
const sessionStore = ref({})

// 计算当前选中的律师信息
const selectedLawyer = computed(() => {
  return chatList.value.find((item) => item.lawyerId === selectedLawyerId.value)
})

// 计算当前聊天记录
const currentMessages = computed(() => {
  return messageStore.value[selectedLawyerId.value] || []
})

// 聊天区域DOM引用
const messageListRef = ref(null)

// 滚动到聊天底部
const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

// 监听消息内容变化，确保流式输出时也能滚动
watch(() => currentMessages.value.map((msg) => msg.content).join(''), scrollToBottom)

// 监听消息变化，自动滚动到底部
watch(() => currentMessages.value.length, scrollToBottom)

// 监听选中律师变化，自动滚动到底部
watch(selectedLawyerId, scrollToBottom)

// 获取当前用户ID
const getUserId = () => {
  return userStore.userInfo.id || 'anonymous'
}

// 从本地存储加载数据
const loadFromLocalStorage = () => {
  try {
    const userId = getUserId()
    const savedChatList = localStorage.getItem(`aiLawyerChatList_${userId}`)
    const savedMessageStore = localStorage.getItem(`aiLawyerMessageStore_${userId}`)
    if (savedChatList) {
      chatList.value = JSON.parse(savedChatList)
    }
    if (savedMessageStore) {
      messageStore.value = JSON.parse(savedMessageStore)
    }
  } catch (error) {
    console.error('加载本地存储失败:', error)
  }
}

// 保存数据到本地存储
const saveToLocalStorage = () => {
  try {
    const userId = getUserId()
    localStorage.setItem(`aiLawyerChatList_${userId}`, JSON.stringify(chatList.value))
    localStorage.setItem(`aiLawyerMessageStore_${userId}`, JSON.stringify(messageStore.value))
  } catch (error) {
    console.error('保存本地存储失败:', error)
  }
}

// 处理新的律师信息
const handleNewLawyer = async (lawyerInfo) => {
  if (!lawyerInfo.lawyerId) return

  try {
    // 调用接口检查律师是否有自定义提示词
    const res = await ragApi.hasCustomPrompt(lawyerInfo.lawyerId)
    if (res.code === 200 && res.data) {
      // 有自定义提示词，可以添加
      // 检查是否已存在
      const existingIndex = chatList.value.findIndex(
        (item) => item.lawyerId === lawyerInfo.lawyerId,
      )

      if (existingIndex === -1) {
        // 添加新律师
        chatList.value.push(lawyerInfo)
      } else {
        // 更新现有律师信息
        chatList.value[existingIndex] = { ...chatList.value[existingIndex], ...lawyerInfo }
      }

      // 选中该律师
      selectedLawyerId.value = lawyerInfo.lawyerId

      // 保存到本地存储
      saveToLocalStorage()
    } else {
      // 没有自定义提示词，提示用户
      ElMessage.warning('该律师暂未创建AI律师助手')
    }
  } catch (error) {
    console.error('检查律师自定义提示词异常：', error)
    ElMessage.error('网络异常，请稍后重试')
  }
}

// 选择律师
const selectLawyer = async (lawyer) => {
  try {
    // 调用接口检查律师是否有自定义提示词
    const res = await ragApi.hasCustomPrompt(lawyer.lawyerId)
    if (res.code === 200 && res.data) {
      // 有自定义提示词，可以聊天
      selectedLawyerId.value = lawyer.lawyerId
    } else {
      // 没有自定义提示词，提示用户并从列表中删除
      ElMessage.warning('该律师暂未创建AI律师助手')
      // 从列表中删除
      chatList.value = chatList.value.filter((item) => item.lawyerId !== lawyer.lawyerId)
      // 清除该律师的聊天记录
      delete messageStore.value[lawyer.lawyerId]
      // 保存到本地存储
      saveToLocalStorage()
      // 如果当前选中的是该律师，清除选中状态
      if (selectedLawyerId.value === lawyer.lawyerId) {
        selectedLawyerId.value = ''
      }
    }
  } catch (error) {
    console.error('检查律师自定义提示词异常：', error)
    ElMessage.error('网络异常，请稍后重试')
  }
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 生成memoryId
const generateMemoryId = (lawyerId) => {
  const userId = getUserId()
  const sessionId = sessionStore.value[lawyerId] || 1
  return `${lawyerId}_${userId}_${sessionId}`
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || !selectedLawyerId.value) {
    ElMessage.warning('请输入内容')
    return
  }

  isLoading.value = true

  try {
    // 确保消息存储存在
    if (!messageStore.value[selectedLawyerId.value]) {
      messageStore.value[selectedLawyerId.value] = []
    }

    // 构建完整消息，包含之前的图片分析结果
    let fullMessage = inputMessage.value

    // 查找最近的图片分析相关消息
    const messages = messageStore.value[selectedLawyerId.value] || []
    const recentMessages = messages.slice(-20) // 查找最近20条消息，确保包含完整的图片分析上下文

    // 查找图片分析相关的消息对（用户请求 + AI回复）
    const imageAnalysisContext = []
    for (let i = 0; i < recentMessages.length; i++) {
      const msg = recentMessages[i]
      // 检查是否是图片分析相关消息
      if (
        msg.content.includes('分析图片：') ||
        msg.content.includes('<img src=') ||
        msg.isImageAnalysis
      ) {
        imageAnalysisContext.push(msg)
      }
    }

    // 如果有图片分析相关消息，将其添加到当前消息中
    if (imageAnalysisContext.length > 0) {
      fullMessage += '\n\n--- 相关图片分析 ---\n'
      imageAnalysisContext.forEach((msg) => {
        // 提取纯文本内容，去除HTML标签
        const textContent = msg.content.replace(/<[^>]+>/g, '')
        fullMessage += textContent + '\n'
      })
    }

    // 添加用户消息
    const userMessage = {
      type: 'user',
      content: inputMessage.value, // 保持显示的消息简洁
    }
    messageStore.value[selectedLawyerId.value].push(userMessage)

    // 生成memoryId
    const memoryId = generateMemoryId(selectedLawyerId.value)

    // 清空输入框
    inputMessage.value = ''
    saveToLocalStorage()

    // 添加AI消息占位
    const aiMessageIndex = messageStore.value[selectedLawyerId.value].length
    messageStore.value[selectedLawyerId.value].push({
      type: 'ai',
      content: '',
    })

    // 直接使用fetch实现流式请求
    const token = sessionStorage.getItem('token')
    const response = await fetch('/api/v1/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        token: token || '',
      },
      body: JSON.stringify({
        memoryId,
        lawyerId: selectedLawyerId.value,
        message: fullMessage,
      }),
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
      throw new Error('网络请求失败')
    }

    // 处理流式响应
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let aiResponse = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      const chunk = decoder.decode(value, { stream: true })
      aiResponse += chunk

      // 更新AI消息内容
      messageStore.value[selectedLawyerId.value][aiMessageIndex].content = aiResponse
    }

    saveToLocalStorage()
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('网络异常，请稍后重试')
    // 添加错误消息
    messageStore.value[selectedLawyerId.value].push({
      type: 'ai',
      content: '网络异常，请稍后再试',
    })
    saveToLocalStorage()
  } finally {
    isLoading.value = false
  }
}

// 打开图片分析对话框
const openImageAnalysisDialog = () => {
  uploadedImages.value = []
  analysisRequest.value = '请分析一下这张图片的内容'
  imageAnalysisDialogVisible.value = true
}

// 处理图片上传变化
const handleImageChange = (file, fileList) => {
  uploadedImages.value = fileList
}

// 处理图片删除
const handleImageRemove = (uploadFile, fileList) => {
  uploadedImages.value = fileList
}

// 处理图片预览
const handlePictureCardPreview = (file) => {
  console.log('预览图片:', file)
}

// 处理语音识别结果
const handleSpeechTextChange = (text) => {
  inputMessage.value = text
}

// 分析图片
const analyzeImage = async () => {
  if (uploadedImages.value.length === 0) return ElMessage.warning('请上传至少一张图片')
  analyzing.value = true

  try {
    // 确保消息存储存在
    if (!messageStore.value[selectedLawyerId.value]) {
      messageStore.value[selectedLawyerId.value] = []
    }

    // 上传图片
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

    // 添加用户消息，标记为图片分析
    messageStore.value[selectedLawyerId.value].push({
      type: 'user',
      content: messageContent,
      isImageAnalysis: true, // 标记为图片分析相关消息
    })
    saveToLocalStorage()

    // 生成memoryId
    const memoryId = generateMemoryId(selectedLawyerId.value)

    // 添加AI消息占位
    const aiMessageIndex = messageStore.value[selectedLawyerId.value].length
    messageStore.value[selectedLawyerId.value].push({
      type: 'ai',
      content: '',
      isImageAnalysis: true, // 标记为图片分析相关消息
    })

    // 调用图片分析接口
    const token = sessionStorage.getItem('token')
    const response = await fetch('/api/v1/ai/analyze-image', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        token: token || '',
      },
      body: JSON.stringify({
        memoryId,
        lawyerId: selectedLawyerId.value,
        imageUrl: imageUrls.join(','),
        message: analysisRequest.value,
      }),
    })

    if (!response.ok) {
      throw new Error('网络请求失败')
    }

    // 处理流式响应
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let aiResponse = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      const chunk = decoder.decode(value, { stream: true })
      aiResponse += chunk

      // 更新AI消息内容
      messageStore.value[selectedLawyerId.value][aiMessageIndex].content = aiResponse
    }

    saveToLocalStorage()
    imageAnalysisDialogVisible.value = false
  } catch (error) {
    console.error('图片分析失败:', error)
    ElMessage.error('网络异常，请稍后重试')
    // 添加错误消息
    messageStore.value[selectedLawyerId.value].push({
      type: 'ai',
      content: '网络异常，请稍后再试',
      isImageAnalysis: true, // 标记为图片分析相关消息
    })
    saveToLocalStorage()
  } finally {
    analyzing.value = false
  }
}

// 清空聊天记录
const clearChat = async () => {
  if (!selectedLawyerId.value) {
    ElMessage.warning('请先选择律师')
    return
  }

  try {
    // 生成memoryId
    const memoryId = generateMemoryId(selectedLawyerId.value)

    // 调用删除聊天记录接口
    const token = sessionStorage.getItem('token')
    const response = await fetch('/api/v1/ai/deleteChat', {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        token: token || '',
      },
      body: `memoryId=${encodeURIComponent(memoryId)}`,
    })

    if (!response.ok) {
      throw new Error('删除聊天记录失败')
    }

    // 清除本地存储中的聊天记录
    delete messageStore.value[selectedLawyerId.value]
    saveToLocalStorage()

    ElMessage.success('聊天记录已清空')
  } catch (error) {
    console.error('清空聊天记录失败:', error)
    ElMessage.error('网络异常，请稍后重试')
  }
}

onMounted(() => {
  // 加载本地存储数据
  loadFromLocalStorage()

  // 初始滚动到底部
  scrollToBottom()

  // 获取路由参数
  const lawyerId = route.query.lawyerId || ''
  const lawyerUserId = route.query.lawyerUserId || ''
  const avatarUrl = route.query.avatarUrl || ''
  const lawyerName = route.query.lawyerName || ''

  console.log('律师ID:', lawyerId)
  console.log('律师用户ID:', lawyerUserId)
  console.log('律师头像:', avatarUrl)
  console.log('律师姓名:', lawyerName)

  // 如果有律师信息，处理新律师
  if (lawyerId) {
    handleNewLawyer({
      lawyerId,
      lawyerUserId,
      avatarUrl,
      lawyerName,
    })
  }
  // 否则不自动选中，显示"请选择咨询的律师"提示
})
</script>

<style scoped>
.ai-lawyer-helper {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 40px 20px;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

h1 {
  color: #333;
  margin: 0;
}

h2 {
  color: #333;
  margin: 0;
  font-size: 18px;
}

h3 {
  color: #333;
  margin: 0 0 20px 0;
  font-size: 16px;
}

.content {
  display: flex;
  gap: 20px;
  height: 600px;
}

/* 左侧聊天列表 */
.chat-list {
  width: 250px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  background-color: #f9f9f9;
  overflow-y: auto;
}

.chat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.chat-item:hover {
  background-color: #f0f0f0;
}

.chat-item.active {
  background-color: #e6f7ff;
  border-left: 4px solid #409eff;
}

.chat-item-info {
  flex: 1;
  min-width: 0;
}

.lawyer-name {
  font-weight: 500;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 右侧聊天区域 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  border-left: 4px solid #409eff;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 15px;
}

.info-details {
  flex: 1;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-area {
  flex: 1;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
  max-height: 400px; /* 限制最大高度，确保滚动效果 */
}

/* 滚动条样式 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.empty-message {
  padding: 20px;
  color: #666;
  text-align: center;
  background-color: #e6f7ff;
  border-radius: 8px;
  align-self: flex-start;
  margin-top: 20px;
}

.message-item {
  margin-bottom: 15px;
  max-width: 80%;
  display: flex;
  flex-direction: column;
}

.message-item.user {
  align-items: flex-end;
  align-self: flex-end;
}

.message-item.ai {
  align-items: flex-start;
  align-self: flex-start;
}

.message-content {
  padding: 10px 15px;
  border-radius: 18px;
  word-wrap: break-word;
  position: relative;
}

.message-item.user .message-content {
  background-color: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.message-item.ai .message-content {
  background-color: #ffffff;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  border: 1px solid #e8e8e8;
}

.input-area {
  padding: 20px;
  background-color: #fff;
  border-top: 1px solid #e4e7ed;
}

.input-box {
  margin-bottom: 12px;
}

.input-box .el-input {
  width: 100%;
}

.input-tips {
  display: flex;
  align-items: center;
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 图片分析相关样式 */
.image-analysis-content {
  padding: 20px 0;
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

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.analysis-request {
  margin-top: 20px;
}

.message-content img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 10px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    padding: 20px;
  }

  .content {
    flex-direction: column;
    height: auto;
  }

  .chat-list {
    width: 100%;
    height: 200px;
  }

  .chat-main {
    height: 500px;
  }

  .input-area {
    flex-direction: column;
  }

  .input-area .el-button {
    align-self: flex-end;
  }
}
</style>
