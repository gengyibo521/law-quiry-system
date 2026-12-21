// src/stores/chat.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from './user'

export const useChatStore = defineStore('chat', () => {
  // const userStore = useUserStore()

  // --- 状态 ---
  const ws = ref(null)
  const isOnline = ref(false)
  const onlineUsers = ref([])
  const allMessageCache = ref({}) // 格式: { [userId]: [] }
  const unreadCounts = ref({}) // 格式: { [userId]: number }
  const currentChatUserId = ref(null) // 当前选中的用户ID

  let messageIdCounter = 0

  // --- Getters ---
  const currentChatUser = computed(() => {
    return (
      onlineUsers.value.find((u) => u.id === currentChatUserId.value) || {
        name: '请选择聊天对象',
        avatar: '',
      }
    )
  })

  const currentChatUserName = computed(() => currentChatUser.value.name)

  const currentMessageList = computed(() => {
    if (!currentChatUserId.value) return []
    return allMessageCache.value[currentChatUserId.value] || []
  })

  // --- Actions ---

  // 初始化连接
  const initWebSocket = () => {
    if (ws.value && ws.value.readyState === WebSocket.OPEN) {
      isOnline.value = true
      return
    }

    const token = sessionStorage.getItem('token')
    if (!token) return

    try {
      ws.value = new WebSocket(`ws://localhost:8080/chat?token=${token}`)

      ws.value.onopen = () => {
        console.log('WebSocket 已连接')
        isOnline.value = true
      }

      ws.value.onmessage = (event) => {
        handleIncomingMessage(event.data)
      }

      ws.value.onerror = (error) => {
        console.error('WebSocket 错误', error)
      }

      ws.value.onclose = () => {
        console.log('WebSocket 已关闭')
        isOnline.value = false
      }
    } catch (error) {
      console.error('连接失败', error)
    }
  }

  // 处理消息
  const handleIncomingMessage = (dataStr) => {
    try {
      const data = JSON.parse(dataStr)

      // 系统消息：更新在线列表
      if (data.system === true && Array.isArray(data.message)) {
        const userInfo = useUserStore().userInfo
        onlineUsers.value = data.message
          .map((u) => ({ name: u.name.trim(), id: parseInt(u.id), avatar: u.avatar || '' }))
          .filter((u) => u.name !== userInfo.name)
        return
      }

      // 普通聊天消息
      const fromUser = onlineUsers.value.find((u) => u.name === data.fromName)
      if (!fromUser) return

      const newMessage = {
        id: generateMessageId(),
        sender: 'lawyer',
        fromName: data.fromName,
        content: data.message,
        time: new Date().getTime(),
      }

      // 存入缓存
      if (!allMessageCache.value[fromUser.id]) {
        allMessageCache.value[fromUser.id] = []
        loadMessagesFromStorage(fromUser.id) // 尝试加载历史
      }
      allMessageCache.value[fromUser.id].push(newMessage)
      saveMessagesToStorage(fromUser.id)

      // 未读计数：如果当前没在和他聊，或者当前页面根本没选中任何人，都加红点
      if (fromUser.id !== currentChatUserId.value) {
        addUnreadCount(fromUser.id)
      }
    } catch (e) {
      console.error('解析消息失败', e)
    }
  }

  // 发送消息
  const sendMessage = (content) => {
    if (!ws.value || ws.value.readyState !== WebSocket.OPEN) {
      ElMessage.error('连接未建立')
      return false
    }
    if (!currentChatUserId.value) {
      ElMessage.warning('请选择聊天对象')
      return false
    }

    const newMessage = {
      id: generateMessageId(),
      sender: 'me',
      content: content.trim(),
      time: new Date().getTime(),
    }

    if (!allMessageCache.value[currentChatUserId.value]) {
      allMessageCache.value[currentChatUserId.value] = []
    }
    allMessageCache.value[currentChatUserId.value].push(newMessage)
    saveMessagesToStorage(currentChatUserId.value)

    ws.value.send(
      JSON.stringify({
        userId: currentChatUserId.value,
        message: content.trim(),
      }),
    )

    return true
  }

  // 选择用户
  const selectUser = (userId) => {
    currentChatUserId.value = userId
    clearUnreadCount(userId) // 选中即清除未读
    if (!allMessageCache.value[userId]) {
      loadMessagesFromStorage(userId)
    }
  }

  // 【新增】重置当前聊天选择（但不删除记录）
  const resetCurrentChat = () => {
    currentChatUserId.value = null
  }

  // 手动下线
  const goOffline = () => {
    if (ws.value) {
      ws.value.close()
      ws.value = null
    }
    isOnline.value = false
    onlineUsers.value = []
    currentChatUserId.value = null
    allMessageCache.value = {}
    unreadCounts.value = {}
    ElMessage.success('已下线')
  }

  // --- 辅助工具 ---
  const generateMessageId = () => `msg_${Date.now()}_${messageIdCounter++}`
  const addUnreadCount = (userId) => {
    unreadCounts.value[userId] = (unreadCounts.value[userId] || 0) + 1
  }
  const clearUnreadCount = (userId) => {
    unreadCounts.value[userId] = 0
  }
  const getUserUnreadCount = (userId) => unreadCounts.value[userId] || 0

  const saveMessagesToStorage = (userId) => {
    try {
      const msgs = allMessageCache.value[userId] || []
      localStorage.setItem(`chat_messages_${userId}`, JSON.stringify(msgs))
    } catch (e) {
      console.error('保存消息失败', e)
    }
  }

  const loadMessagesFromStorage = (userId) => {
    try {
      const stored = localStorage.getItem(`chat_messages_${userId}`)
      if (stored) {
        allMessageCache.value[userId] = JSON.parse(stored)
      }
    } catch (e) {
      console.error('加载消息失败', e)
    }
  }

  const clearCurrentMessages = () => {
    if (currentChatUserId.value) {
      allMessageCache.value[currentChatUserId.value] = []
      saveMessagesToStorage(currentChatUserId.value)
    }
  }

  return {
    ws,
    isOnline,
    onlineUsers,
    currentChatUserId,
    unreadCounts,
    currentChatUser,
    currentChatUserName,
    currentMessageList,
    initWebSocket,
    sendMessage,
    selectUser,
    goOffline,
    getUserUnreadCount,
    clearCurrentMessages,
    resetCurrentChat, // 导出新方法
  }
})
