<template>
  <div class="chat-view-container">
    <h1 class="page-title">欢迎构建智能助手</h1>

    <!-- 创建确认 -->
    <el-dialog v-model="showConfirmDialog" title="创建智能助手" width="500px" center>
      <div class="confirm-content">
        <p>您即将创建一个智能法律助手，它将帮助您处理法律咨询和文件分析。</p>
        <p class="legal-notice">
          <strong>法律规范提醒：</strong
          >智能助手提供的建议仅供参考，不能替代专业律师的意见。请确保您的使用符合相关法律法规。
        </p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelCreate">取消</el-button>
          <el-button type="primary" @click="confirmCreate">确认创建</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 智能助手创建表单 -->
    <div v-if="!isFirstTime" class="create-form">
      <!-- 助手名称 -->
      <div class="form-item">
        <h3>请为他提供一个好听的名字吧</h3>
        <el-input v-model="assistantName" placeholder="输入智能助手名称" class="name-input" />
      </div>

      <!-- 任务描述 -->
      <div class="form-item">
        <h3>请告诉他他要完成的任务（记得提交哦）</h3>
        <el-input
          v-model="systemPrompt"
          type="textarea"
          :rows="4"
          placeholder="描述智能助手的任务和职责"
          class="task-input"
        />
        <div class="form-actions" style="margin-top: 20px">
          <el-button type="success" @click="completeCreate">提交</el-button>
        </div>
      </div>

      <!-- 知识库上传 -->
      <div class="form-item">
        <h3>请上传知识库</h3>
        <p class="upload-hint">一次只能上传一个文件，支持多种文档格式</p>
        <el-upload
          class="upload-demo"
          action="/api/v1/lawyer/document/upload"
          :data="{ lawyerId: lawyerId }"
          :headers="uploadHeaders"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :auto-upload="true"
          :limit="1"
          :multiple="false"
        >
          <el-button type="primary">上传文件</el-button>
          <template #tip>
            <div class="el-upload__tip">支持上传PDF、Word、Excel等格式文件</div>
          </template>
        </el-upload>
      </div>

      <!-- 已上传文件列表 -->
      <div class="form-item">
        <h3>已上传的文件列表</h3>
        <el-table :data="documentList" style="width: 100%" v-if="documentList.length > 0">
          <el-table-column label="文件名" width="300">
            <template #default="scope">
              {{ scope.row.fileName || scope.row.name }}
            </template>
          </el-table-column>
          <el-table-column label="大小" width="100">
            <template #default="scope">
              {{ formatFileSize(scope.row.fileSize || scope.row.size) }}
            </template>
          </el-table-column>
          <el-table-column label="上传时间" width="200">
            <template #default="scope">
              {{ scope.row.uploadTime }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button type="primary" size="small" @click="previewDocument(scope.row)">
                预览
              </el-button>
              <el-button type="danger" size="small" @click="deleteDocument(scope.row.id)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-else class="empty-list">暂无上传文件</div>
      </div>

      <!-- 操作按钮 -->
      <div class="form-actions">
        <el-button type="primary" @click="showChatDialog = true">对话测试</el-button>
      </div>
    </div>

    <!-- 对话测试弹窗 -->
    <el-dialog
      v-model="showChatDialog"
      title="智能助手测试"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="chat-dialog-content">
        <div class="chat-messages" ref="chatMessagesRef">
          <div
            v-for="(message, index) in chatMessages"
            :key="index"
            :class="['message-item', message.type]"
          >
            <div class="message-content">{{ message.content }}</div>
          </div>
        </div>
        <div class="chat-input-area">
          <el-input v-model="chatInput" placeholder="输入您的问题..." @keyup.enter="sendMessage" />
          <el-button type="primary" @click="sendMessage">发送</el-button>
          <el-button type="danger" @click="clearChat">清空会话</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import ragApi from '../../../api/rag'
import { useUserStore } from '../../../stores/user'

// 状态管理
const showConfirmDialog = ref(false)
const isFirstTime = ref(true)
const assistantName = ref('')
const systemPrompt = ref('')
const documentList = ref([])
const showChatDialog = ref(false)
const chatMessages = ref([])
const chatInput = ref('')

// 本地存储键名
const CHAT_MESSAGES_KEY = 'chat_messages'

// 从store中获取用户信息
const userStore = useUserStore()
const lawyerId = computed(() => userStore.lawyerId)
const userId = computed(() => userStore.userId)

// 生命周期
onMounted(() => {
  checkPromptExists()
  loadChatMessages()
})

// 加载聊天消息
const loadChatMessages = () => {
  try {
    const savedMessages = localStorage.getItem(CHAT_MESSAGES_KEY)
    if (savedMessages) {
      chatMessages.value = JSON.parse(savedMessages)
    }
  } catch (error) {
    console.error('加载聊天消息失败:', error)
  }
}

// 保存聊天消息
const saveChatMessages = () => {
  try {
    localStorage.setItem(CHAT_MESSAGES_KEY, JSON.stringify(chatMessages.value))
  } catch (error) {
    console.error('保存聊天消息失败:', error)
  }
}

// 检查是否已有提示词
const checkPromptExists = async () => {
  try {
    const data = await ragApi.getPrompt(lawyerId.value)
    console.log('检查提示词结果:', data)
    if (data && data.data) {
      isFirstTime.value = false
      // 解析提示词，分离assistantName和systemPrompt
      let prompt = data.data
      // 去掉日期部分
      prompt = prompt.replace(/，今天是 \{\{current_date\}\}。$/, '')
      const nameMatch = prompt.match(/你的名字叫(.*?)，你的任务是/)
      if (nameMatch && nameMatch[1]) {
        assistantName.value = nameMatch[1]
        systemPrompt.value = prompt.replace(/你的名字叫.*?，你的任务是/, '')
      } else {
        systemPrompt.value = prompt
      }
      // 加载已上传的文档
      getDocumentList()
    } else {
      isFirstTime.value = true
    }
    // 无论是否是第一次，都显示确认对话框
    showConfirmDialog.value = true
  } catch (error) {
    console.error('检查提示词失败:', error)
    isFirstTime.value = true
    // 无论是否是第一次，都显示确认对话框
    showConfirmDialog.value = true
  }
}

// 确认创建
const confirmCreate = () => {
  showConfirmDialog.value = false
  isFirstTime.value = false
}

// 取消创建
const cancelCreate = () => {
  showConfirmDialog.value = false
  isFirstTime.value = true
}

// 上传文件的请求头，包含token
const uploadHeaders = computed(() => {
  return {
    token: sessionStorage.getItem('token') || '',
  }
})

// 上传成功处理
const handleUploadSuccess = async (response) => {
  console.log('上传成功:', response)
  if (response && response.code === 200) {
    ElMessage.success('文件上传成功')
    getDocumentList()
  } else {
    ElMessage.error('文件上传失败')
  }
}

// 上传失败处理
const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('文件上传失败，请检查token是否有效')
}

// 获取文档列表
const getDocumentList = async () => {
  try {
    const data = await ragApi.getDocumentList(lawyerId.value)
    console.log('获取到文档列表:', data)
    documentList.value = data.data
  } catch (error) {
    console.error('获取文档列表失败:', error)
  }
}

// 删除文档
const deleteDocument = async (id) => {
  try {
    await ragApi.deleteDocument(id)
    ElMessage.success('文档删除成功')
    getDocumentList()
  } catch (error) {
    console.error('删除文档失败:', error)
    ElMessage.error('文档删除失败')
  }
}

// 预览文档
const previewDocument = (document) => {
  // 这里可以实现文档预览功能
  ElMessage.info('预览功能待实现: ' + (document.fileName || document.name))
}

// 完成创建
const completeCreate = async () => {
  if (!systemPrompt.value) {
    ElMessage.warning('请填写智能助手的任务描述')
    return
  }

  try {
    // 拼接提示词
    const prompt = `你的名字叫${assistantName.value || '智能助手'}，你的任务是${systemPrompt.value}，今天是 {{current_date}}。`
    await ragApi.savePrompt(lawyerId.value, prompt)
    ElMessage.success('智能助手创建成功')
  } catch (error) {
    console.error('保存提示词失败:', error)
    ElMessage.error('智能助手创建失败')
  }
}

// 构建memoryId: lawyerId_userId_sessionId，默认sessionId为1
const getMemoryId = () => {
  return `${lawyerId.value}_${userId.value}_1`
}

// 发送消息
const sendMessage = async () => {
  if (!chatInput.value) return

  // 添加用户消息
  chatMessages.value.push({
    type: 'user',
    content: chatInput.value,
  })

  // 保存聊天消息到本地存储
  saveChatMessages()

  // 为助手回复预留位置
  const assistantMessageIndex = chatMessages.value.length
  chatMessages.value.push({
    type: 'assistant',
    content: '',
  })

  try {
    // 使用fetch API处理流式响应
    console.log('发送消息:', chatInput.value)
    console.log('律师ID:', lawyerId.value)
    console.log('用户ID:', userId.value)

    const memoryId = getMemoryId()
    console.log('memoryId:', memoryId)

    const response = await fetch('/api/v1/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        token: sessionStorage.getItem('token') || '',
      },
      body: JSON.stringify({
        memoryId: memoryId,
        lawyerId: lawyerId.value,
        message: chatInput.value,
      }),
    })
    // const response = await ragApi.chatWithAssistant(lawyerId.value, chatInput.value, memoryId)

    if (!response.ok) {
      // 处理401错误，跳转到登录页
      if (response.status === 401) {
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('isLawyer')
        const currentPath = window.location.pathname + window.location.search
        window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}&needLogin=1`
        return
      }
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    // 处理流式响应
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let accumulatedContent = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      // 解码并累加内容
      const chunk = decoder.decode(value, { stream: true })
      accumulatedContent += chunk

      // 更新助手回复内容
      chatMessages.value[assistantMessageIndex].content = accumulatedContent

      // 保存聊天消息到本地存储
      saveChatMessages()

      // 滚动到底部
      scrollToBottom()
    }

    console.log('流式响应完成')
  } catch (error) {
    console.error('对话失败:', error)
    chatMessages.value[chatMessages.value.length - 1].content = '抱歉，系统出现错误，请稍后再试'
    // 保存聊天消息到本地存储
    saveChatMessages()
  } finally {
    chatInput.value = ''
    // 滚动到底部
    scrollToBottom()
  }
}

// 清空会话
const clearChat = async () => {
  try {
    const memoryId = getMemoryId()
    console.log('清空会话，memoryId:', memoryId)

    await ragApi.deleteChat(memoryId)
    chatMessages.value = []
    // 清除本地存储中的聊天消息
    localStorage.removeItem(CHAT_MESSAGES_KEY)
    ElMessage.success('会话已清空')
  } catch (error) {
    console.error('清空会话失败:', error)
    ElMessage.error('清空会话失败')
  }
}

// 滚动到底部
const scrollToBottom = () => {
  setTimeout(() => {
    const chatMessagesEl = document.querySelector('.chat-messages')
    if (chatMessagesEl) {
      chatMessagesEl.scrollTop = chatMessagesEl.scrollHeight
      console.log('滚动到底部')
    } else {
      console.log('未找到聊天消息容器')
    }
  }, 100)
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB'
  }
}
</script>

<style scoped>
.chat-view-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  font-family: 'Arial', sans-serif;
}

.page-title {
  text-align: center;
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 40px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e0e0e0;
}

.confirm-content {
  line-height: 1.6;
}

.legal-notice {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f5f5;
  border-left: 4px solid #409eff;
  border-radius: 4px;
  font-size: 14px;
}

.create-form {
  background-color: #f9f9f9;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.form-item {
  margin-bottom: 30px;
}

.form-item h3 {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.upload-hint {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
}

.name-input,
.task-input {
  width: 100%;
}

.empty-list {
  text-align: center;
  padding: 40px;
  color: #999;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

.chat-dialog-content {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  border-bottom: 1px solid #e0e0e0;
  margin-bottom: 15px;
}

.message-item {
  margin-bottom: 15px;
  max-width: 80%;
}

.message-item.user {
  align-self: flex-end;
  margin-left: auto;
}

.message-item.assistant {
  align-self: flex-start;
}

.message-content {
  padding: 10px 15px;
  border-radius: 18px;
  word-wrap: break-word;
}

.message-item.user .message-content {
  background-color: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
}

.message-item.assistant .message-content {
  background-color: #f0f0f0;
  color: #333;
  border-bottom-left-radius: 4px;
}

.chat-input-area {
  display: flex;
  gap: 10px;
}

.chat-input-area .el-input {
  flex: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-view-container {
    padding: 20px 10px;
  }

  .create-form {
    padding: 20px;
  }

  .form-actions {
    flex-direction: column;
    align-items: center;
  }

  .form-actions button {
    width: 100%;
    max-width: 200px;
  }
}
</style>
