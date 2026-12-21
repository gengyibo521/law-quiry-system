import request from '@/api/lawyer'

/**
 * 上传文件到阿里云OSS
 * @param {File} file - 要上传的文件
 * @returns {Promise} - 返回上传结果
 */
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)

  return request.post('/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })
}

/**
 * 上传头像
 * @param {File} file - 头像文件
 * @returns {Promise} - 返回上传结果
 */
export function uploadAvatar(file) {
  return uploadFile(file)
}
