import request from './lawyer'

// 智能客服相关API
const ragApi = {
  // 获取律师的系统提示词
  getPrompt: (lawyerId) => {
    return request.get('/lawyer/prompt/get', {
      params: { lawyerId },
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
    })
  },

  // 保存律师的系统提示词
  savePrompt: (lawyerId, systemPrompt) => {
    return request.post(
      '/lawyer/prompt/save',
      {
        lawyerId,
        systemPrompt,
      },
      {
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
        },
      },
    )
  },

  // 上传文档到知识库
  uploadDocument: (lawyerId, formData) => {
    return request.post('/lawyer/document/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    })
  },

  // 获取文档列表
  getDocumentList: (lawyerId) => {
    return request.get('/lawyer/document/list', {
      params: { lawyerId },
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
    })
  },

  // 删除文档
  deleteDocument: (id) => {
    return request.delete(`/lawyer/document/delete/${id}`)
  },

  // 与智能助手对话（流式）
  chatWithAssistant: (lawyerId, message, memoryId) => {
    return request.post(
      '/ai/chat',
      {
        memoryId,
        lawyerId,
        message,
      },
      {
        headers: {
          'Content-Type': 'application/json',
        },
      },
    )
  },

  // 删除聊天记录
  deleteChat: (memoryId) => {
    return request.delete('/ai/deleteChat', {
      params: { memoryId },
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
    })
  },

  // 判断是否存在自定义提示词（返回true则有可用提示词即创建了AI助手）
  hasCustomPrompt: (lawyerId) => {
    return request.get('/lawyer/prompt/hasCustomPrompt', {
      params: { lawyerId },
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
    })
  },
}

export default ragApi
