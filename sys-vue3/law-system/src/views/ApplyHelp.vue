<template>
  <div class="apply-help-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>法律咨询求助</h1>
      <p>在这里发布您的法律问题，获取专业律师的帮助</p>
    </div>

    <!-- 操作按钮（仅普通用户可见） -->
    <div v-if="!isLawyerUser" class="add-button-section">
      <el-button type="primary" size="large" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        新增求助
      </el-button>
      <el-button type="warning" size="large" @click="showMyApplications" style="margin-left: 10px">
        <el-icon><Edit /></el-icon>
        修改求助
      </el-button>
    </div>

    <!-- 新增/修改求助对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      :title="isEditMode ? '修改法律求助' : '发布法律求助'"
      width="600px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form ref="publishFormRef" :model="publishForm" :rules="publishRules" label-width="120px">
        <!-- 咨询类型 -->
        <el-form-item label="咨询类型" prop="consultType">
          <el-select
            v-model="publishForm.consultType"
            multiple
            placeholder="请选择咨询类型"
            style="width: 100%"
          >
            <el-option v-for="type in consultTypes" :key="type" :label="type" :value="type" />
          </el-select>
        </el-form-item>

        <!-- 咨询标题 -->
        <el-form-item label="咨询标题" prop="title">
          <el-input
            v-model="publishForm.title"
            placeholder="请输入咨询标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <!-- 问题描述 -->
        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="publishForm.description"
            type="textarea"
            :rows="5"
            placeholder="请详细描述您的问题..."
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <!-- 上传图片 -->
        <el-form-item label="上传图片" prop="images">
          <el-upload
            v-model:file-list="publishForm.images"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :limit="9"
            accept="image/*"
            :disabled="uploadLoading"
          >
            <el-icon v-if="!uploadLoading"><Plus /></el-icon>
            <el-icon v-else class="is-loading"><Loading /></el-icon>
          </el-upload>
          <span class="form-tip">最多可上传 9 张图片</span>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <!-- 显示删除按钮的条件：is_public_help = 1, is_resolved = 0, apply_status = 3 -->
          <el-button
            v-if="
              isEditMode &&
              currentEditItem &&
              currentEditItem.isPublicHelp === 1 &&
              currentEditItem.isResolved === 0 &&
              currentEditItem.applyStatus === 3
            "
            type="danger"
            @click="handleDeleteFromEdit"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
          <!-- 显示拒绝此律师按钮的条件：apply_status = 1 (已接受) -->
          <el-button
            v-if="isEditMode && currentEditItem && currentEditItem.applyStatus === 1"
            type="warning"
            @click="handleRejectLawyer"
          >
            <el-icon><CircleClose /></el-icon>
            拒绝此律师
          </el-button>
          <el-button type="primary" @click="submitHelp" :loading="submitLoading">
            {{ isEditMode ? '修改求助' : '发布求助' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 公共求助列表 -->
    <div class="list-section">
      <el-card shadow="hover" class="list-card">
        <template #header>
          <div class="card-header">
            <el-icon><List /></el-icon>
            <span>公共求助列表</span>
            <span class="list-count">({{ consultList.length }}条)</span>
          </div>
        </template>

        <!-- 搜索和筛选 -->
        <div class="search-filter">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索求助标题..."
            clearable
            style="width: 300px"
            @clear="loadConsultList"
            @keyup.enter="loadConsultList"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select
            v-model="filterType"
            placeholder="筛选类型"
            clearable
            style="width: 150px; margin-left: 10px"
            @change="loadConsultList"
          >
            <el-option label="全部类型" value="" />
            <el-option v-for="type in consultTypes" :key="type" :label="type" :value="type" />
          </el-select>

          <el-button type="primary" @click="loadConsultList" style="margin-left: 10px">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>

        <!-- 列表 -->
        <div v-if="consultList.length > 0" class="consult-list">
          <el-card v-for="item in consultList" :key="item.id" class="consult-item" shadow="hover">
            <div class="consult-header">
              <el-tag size="small" type="info">{{ item.consultType }}</el-tag>
              <h3 class="consult-title">{{ item.title }}</h3>
              <span class="consult-status" :class="getStatusClass(item.applyStatus)">
                {{ item.applyStatusText }}
              </span>
            </div>

            <div class="consult-content">
              <p class="consult-description">{{ item.description }}</p>

              <!-- 图片展示 -->
              <div v-if="item.images && item.images.length > 0" class="consult-images">
                <el-image
                  v-for="(img, index) in item.images.slice(0, 3)"
                  :key="index"
                  :src="img.imageUrl"
                  :preview-src-list="item.images.map((i) => i.imageUrl)"
                  class="consult-image-item"
                  fit="cover"
                />
                <div v-if="item.images.length > 3" class="image-count">
                  +{{ item.images.length - 3 }}
                </div>
              </div>
            </div>

            <div class="consult-footer">
              <span class="consult-time">
                <el-icon><Clock /></el-icon>
                {{ formatDate(item.applyTime) }}
              </span>
              <div class="consult-actions">
                <el-button
                  v-if="isLawyerUser"
                  type="info"
                  size="small"
                  @click="viewApplyDetail(item)"
                >
                  查看详情
                </el-button>
                <el-button
                  v-if="isLawyerUser && item.applyStatus === 3"
                  type="primary"
                  size="small"
                  @click="acceptConsult(item)"
                >
                  接受订单
                </el-button>
                <el-button
                  v-if="isLawyerUser"
                  type="success"
                  size="small"
                  @click="connectUser(item)"
                >
                  <el-icon><Phone /></el-icon>
                  联系用户
                </el-button>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="consultList.length === 0 && !loading" description="暂无求助信息" />

        <!-- 加载中 -->
        <el-skeleton :rows="3" animated v-if="loading" />

        <!-- 分页 -->
        <div class="pagination-area" v-if="total > 0">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>

    <!-- 我的申请列表对话框 -->
    <el-dialog
      v-model="myApplicationsVisible"
      title="我的求助申请"
      width="800px"
      append-to-body
      :close-on-click-modal="false"
    >
      <!-- 列表 -->
      <div v-if="myApplications.length > 0" class="my-applications-list">
        <el-card v-for="item in myApplications" :key="item.id" class="consult-item" shadow="hover">
          <div class="consult-header">
            <el-tag size="small" type="info">{{ item.consultType }}</el-tag>
            <h3 class="consult-title">{{ item.title }}</h3>
            <span class="consult-status" :class="getStatusClass(item.applyStatus)">
              {{ item.applyStatusText }}
            </span>
          </div>

          <div class="consult-content">
            <p class="consult-description">{{ item.description }}</p>

            <!-- 图片展示 -->
            <div v-if="item.images && item.images.length > 0" class="consult-images">
              <el-image
                v-for="(img, index) in item.images.slice(0, 3)"
                :key="index"
                :src="img.imageUrl"
                :preview-src-list="item.images.map((i) => i.imageUrl)"
                class="consult-image-item"
                fit="cover"
              />
              <div v-if="item.images.length > 3" class="image-count">
                +{{ item.images.length - 3 }}
              </div>
            </div>
          </div>

          <div class="consult-footer">
            <span class="consult-time">
              <el-icon><Clock /></el-icon>
              {{ formatDate(item.applyTime) }}
            </span>
            <div class="consult-actions">
              <el-button type="primary" size="small" @click="editMyApplication(item)">
                <el-icon><Edit /></el-icon>
                修改
              </el-button>
              <!-- 显示删除按钮的条件：is_public_help = 1, is_resolved = 0, apply_status = 3 -->
              <el-button
                v-if="item.isPublicHelp === 1 && item.isResolved === 0 && item.applyStatus === 3"
                type="danger"
                size="small"
                @click="deleteMyApplication(item)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
              <!-- 显示拒绝此律师按钮的条件：apply_status = 1 -->
              <el-button
                v-if="item.applyStatus === 1"
                type="warning"
                size="small"
                @click="rejectLawyerFromList(item)"
              >
                <el-icon><CircleClose /></el-icon>
                拒绝此律师
              </el-button>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="myApplications.length === 0" description="暂无申请信息" />
    </el-dialog>

    <!-- 申请详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="申请详情"
      width="800px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div v-if="currentApplyDetail" class="apply-detail">
        <!-- 申请基本信息 -->
        <el-card class="mb-4" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>申请基本信息</span>
            </div>
          </template>

          <div class="detail-item">
            <span class="detail-label">咨询类型：</span>
            <span class="detail-value">{{ currentApplyDetail.consultType }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">标题：</span>
            <span class="detail-value">{{ currentApplyDetail.title }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">状态：</span>
            <span class="detail-value" :class="getStatusClass(currentApplyDetail.applyStatus)">
              {{ currentApplyDetail.applyStatusText }}
            </span>
          </div>
          <div class="detail-item">
            <span class="detail-label">申请时间：</span>
            <span class="detail-value">{{ formatDate(currentApplyDetail.applyTime) }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">问题描述：</span>
            <div class="detail-value">{{ currentApplyDetail.description }}</div>
          </div>

          <!-- 图片展示 -->
          <div
            v-if="currentApplyDetail.images && currentApplyDetail.images.length > 0"
            class="detail-item"
          >
            <span class="detail-label">相关图片：</span>
            <div class="consult-images">
              <el-image
                v-for="(img, index) in currentApplyDetail.images"
                :key="index"
                :src="img.imageUrl"
                :preview-src-list="currentApplyDetail.images.map((i) => i.imageUrl)"
                class="consult-image-item"
                fit="cover"
              />
            </div>
          </div>
        </el-card>

        <!-- 用户信息 -->
        <el-card v-if="currentUserInfo" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>用户信息</span>
            </div>
          </template>

          <div class="detail-item">
            <span class="detail-label">用户名：</span>
            <span class="detail-value">{{ currentUserInfo.name }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">手机号：</span>
            <span class="detail-value">{{ currentUserInfo.phone }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">邮箱：</span>
            <span class="detail-value">{{ currentUserInfo.email }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">所在地：</span>
            <span class="detail-value">{{ currentUserInfo.location }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">注册时间：</span>
            <span class="detail-value">{{ formatDate(currentUserInfo.registerDate) }}</span>
          </div>
        </el-card>

        <el-empty v-else description="暂无用户信息" />
      </div>

      <el-empty v-else description="暂无详情信息" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  submitConsultApply,
  getPublicConsultApplies,
  getConsultAppliesByUserId,
  updateConsultApply,
  deleteConsultApply,
  cancelConsultApply,
  getUserInfo,
} from '@/api/user/user'
import { uploadAvatar } from '@/api/upload'

const userStore = useUserStore()
const router = useRouter()

// 计算属性：是否是律师
const isLawyerUser = computed(() => userStore.isLawyerUser())

// 咨询类型选项
const consultTypes = [
  '劳动纠纷',
  '合同纠纷',
  '婚姻家庭',
  '交通事故',
  '房产纠纷',
  '债权债务',
  '损害赔偿',
  '公司经营',
  '刑事辩护',
  '知识产权',
]

// 发布表单
const publishFormRef = ref(null)
const publishForm = reactive({
  consultType: [],
  title: '',
  description: '',
  images: [],
})

// 对话框状态
const addDialogVisible = ref(false)
const myApplicationsVisible = ref(false)
const myApplications = ref([])
const isEditMode = ref(false)
const currentEditId = ref(null)
const currentEditItem = ref(null)
const detailDialogVisible = ref(false)
const currentApplyDetail = ref(null)
const currentUserInfo = ref(null)

// 表单验证规则
const publishRules = {
  consultType: [{ required: true, message: '请至少选择一个咨询类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入咨询标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度应在 5-100 个字符之间', trigger: 'blur' },
  ],
  description: [
    { required: true, message: '请输入问题描述', trigger: 'blur' },
    { min: 10, max: 1000, message: '描述长度应在 10-1000 个字符之间', trigger: 'blur' },
  ],
}

// 提交加载状态
const submitLoading = ref(false)
// 上传加载状态
const uploadLoading = ref(false)

// 列表相关
const consultList = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const filterType = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 获取状态样式
const getStatusClass = (status) => {
  switch (status) {
    case 1:
      return 'status-accepted'
    case 2:
      return 'status-rejected'
    case 3:
      return 'status-pending'
    default:
      return ''
  }
}

// 图片变化处理
const handleImageChange = async (file, fileList) => {
  // 检查文件类型和大小
  const isJPG = file.raw.type === 'image/jpeg' || file.raw.type === 'image/png'
  const isLt2M = file.raw.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('只能上传JPG/PNG图片!')
    return
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB!')
    return
  }

  try {
    uploadLoading.value = true

    // 调用上传API
    const res = await uploadAvatar(file.raw)
    if (res.code === 200) {
      // 上传成功，设置图片URL
      const uploadedFile = {
        name: file.name,
        url: res.data,
        raw: file.raw,
      }

      // 更新文件列表
      const updatedList = [...fileList]
      const index = updatedList.findIndex((item) => item.uid === file.uid)
      if (index !== -1) {
        updatedList[index] = uploadedFile
      }

      publishForm.images = updatedList
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error('图片上传失败')
    }
  } catch (error) {
    console.error('上传图片失败:', error)
    ElMessage.error('网络异常，上传失败')
  } finally {
    uploadLoading.value = false
  }
}

// 图片移除处理
const handleImageRemove = (file, fileList) => {
  publishForm.images = fileList
}

// 显示新增对话框
const showAddDialog = () => {
  // 重置表单
  publishForm.consultType = []
  publishForm.title = ''
  publishForm.description = ''
  publishForm.images = []
  isEditMode.value = false
  currentEditId.value = null
  currentEditItem.value = null
  addDialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (item) => {
  // 回显数据
  publishForm.consultType = item.consultType ? item.consultType.split(',') : []
  publishForm.title = item.title || ''
  publishForm.description = item.description || ''
  publishForm.images = item.images
    ? item.images.map((img) => ({
        name: img.imageName,
        url: img.imageUrl,
      }))
    : []
  isEditMode.value = true
  currentEditId.value = item.id
  currentEditItem.value = item
  addDialogVisible.value = true
  // 关闭我的申请列表对话框
  myApplicationsVisible.value = false
}

// 提交求助
const submitHelp = async () => {
  if (!publishFormRef.value) return

  await publishFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      // 获取当前登录用户 ID
      const currentUserId = userStore.userInfo?.id
      if (!currentUserId) {
        ElMessage.error('用户未登录，请先登录')
        return
      }

      // 构建提交数据
      const submitData = {
        id: isEditMode.value ? currentEditId.value : undefined,
        userId: currentUserId,
        consultType: publishForm.consultType.join(','), // 转换为逗号分隔的字符串
        title: publishForm.title,
        description: publishForm.description,
        applyStatus: isEditMode.value ? currentEditItem.value.applyStatus : 3, // 编辑模式下保留原始状态，否则默认为待接单
        isResolved: isEditMode.value ? currentEditItem.value.isResolved : 0, // 编辑模式下保留原始状态，否则默认为未解决
        isPublicHelp: 1, // 公共求助
        images: publishForm.images.map((img, index) => ({
          imageName: img.name,
          imageUrl: img.url, // 只使用上传后返回的URL
          sort: index + 1,
        })),
      }

      // 调用 API
      let res
      if (isEditMode.value && currentEditId.value) {
        res = await updateConsultApply(submitData)
      } else {
        res = await submitConsultApply(submitData)
      }

      if (res.code === 200) {
        ElMessage.success(isEditMode.value ? '求助修改成功' : '求助发布成功')
        // 关闭对话框
        addDialogVisible.value = false
        // 重置表单
        publishFormRef.value.resetFields()
        // 刷新列表
        loadConsultList()
        // 如果是修改操作，刷新我的申请列表
        if (isEditMode.value) {
          showMyApplications()
        }
      } else {
        ElMessage.error(res.msg || (isEditMode.value ? '求助修改失败' : '求助发布失败'))
      }
    } catch (error) {
      console.error('提交求助异常:', error)
      ElMessage.error('网络异常，发布求助失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 加载咨询列表
const loadConsultList = async () => {
  try {
    loading.value = true

    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }

    const res = await getPublicConsultApplies(params)

    if (res.code === 200 && res.data) {
      let list = res.data

      // 搜索过滤
      if (searchKeyword.value) {
        list = list.filter(
          (item) =>
            item.title.includes(searchKeyword.value) ||
            item.description.includes(searchKeyword.value),
        )
      }

      // 类型过滤
      if (filterType.value) {
        list = list.filter((item) => item.consultType === filterType.value)
      }

      consultList.value = list
      // 假设返回的数据中包含total字段，如果没有则使用list.length
      total.value = res.total || list.length
    } else {
      ElMessage.error('获取求助列表失败')
      consultList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取求助列表异常:', error)
    ElMessage.error('网络异常，获取求助列表失败')
    consultList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  loadConsultList()
}

// 页码变化
const handleCurrentChange = (val) => {
  pageNum.value = val
  loadConsultList()
}

// 接受咨询（律师）
const acceptConsult = (item) => {
  ElMessageBox.confirm(`确定要接受「${item.title}」的咨询吗？`, '接受咨询', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'primary',
  })
    .then(async () => {
      try {
        const currentUser = userStore.userInfo
        if (!currentUser || !currentUser.id) {
          ElMessage.error('用户未登录，请先登录')
          return
        }

        // 构建更新数据
        const updateData = {
          id: item.id, // 咨询申请ID
          lawyerId: currentUser.lawyerId, // 律师ID
          applyStatus: 1, // 已接单
          lawyerUserId: currentUser.id, // 律师用户ID
          userId: item.userId,
          consultType: item.consultType,
          title: item.title,
          description: item.description,
          isPublicHelp: item.isPublicHelp,
        }

        // 调用更新API
        const res = await updateConsultApply(updateData)

        if (res.code === 200) {
          ElMessage.success('已接受咨询')
          // 刷新列表
          loadConsultList()
        } else {
          ElMessage.error(res.msg || '接受咨询失败')
        }
      } catch (error) {
        console.error('接受咨询异常:', error)
        ElMessage.error('网络异常，接受咨询失败')
      }
    })
    .catch(() => {
      // 取消操作
    })
}

// 查看申请详情
const viewApplyDetail = async (item) => {
  try {
    // // 显示加载状态
    // const loading = ElMessage.loading('获取详情中...', {
    //   duration: 0,
    //   forbidClick: true,
    // })

    // 获取申请详情
    currentApplyDetail.value = item

    // 获取用户信息
    if (item.userId) {
      const userRes = await getUserInfo(item.userId)
      if (userRes.code === 200 && userRes.data) {
        currentUserInfo.value = userRes.data
      } else {
        ElMessage.warning('获取用户信息失败')
        currentUserInfo.value = null
      }
    }

    // 显示详情对话框
    detailDialogVisible.value = true

    // 关闭加载状态
  } catch (error) {
    console.error('获取详情异常:', error)
    ElMessage.error('网络异常，获取详情失败')
  }
}

// 联系用户
const connectUser = (item) => {
  const currentUserId = userStore.userInfo?.id
  if (!currentUserId) {
    ElMessage.error('用户未登录，请先登录')
    return
  }

  // 跳转到ConnectLawyer页面，并传递律师的用户id
  router.push({
    path: '/ConnectLawyer',
    query: {
      user_id: item.userId,
      lawyerUserId: currentUserId,
    },
  })
}

// 显示我的申请列表
// 显示我的申请列表
const showMyApplications = async () => {
  try {
    const currentUserId = userStore.userInfo?.id
    if (!currentUserId) {
      ElMessage.error('用户未登录，请先登录')
      return
    }

    const res = await getConsultAppliesByUserId(currentUserId, true)
    if (res.code === 200 && res.data) {
      myApplications.value = res.data
      myApplicationsVisible.value = true
    } else {
      ElMessage.error('获取我的申请列表失败')
      myApplications.value = []
    }
  } catch (error) {
    console.error('获取我的申请列表异常:', error)
    ElMessage.error('网络异常，获取我的申请列表失败')
    myApplications.value = []
  }
}

// 编辑我的申请
const editMyApplication = (item) => {
  showEditDialog(item)
}

// 删除我的申请
const deleteMyApplication = (item) => {
  ElMessageBox.confirm(`确定要删除申请「${item.title}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        const res = await deleteConsultApply(item.id)
        if (res.code === 200) {
          ElMessage.success('申请删除成功')
          // 刷新列表
          showMyApplications()
          // 刷新公共求助列表
          loadConsultList()
        } else {
          ElMessage.error(res.msg || '申请删除失败')
        }
      } catch (error) {
        console.error('删除申请异常:', error)
        ElMessage.error('网络异常，删除申请失败')
      }
    })
    .catch(() => {
      // 取消操作
    })
}

// 从编辑弹框中删除
const handleDeleteFromEdit = () => {
  if (!currentEditItem.value) return

  ElMessageBox.confirm(`确定要删除申请「${currentEditItem.value.title}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        const res = await deleteConsultApply(currentEditItem.value.id)
        if (res.code === 200) {
          ElMessage.success('申请删除成功')
          // 关闭弹框
          addDialogVisible.value = false
          // 刷新列表
          showMyApplications()
          // 刷新公共求助列表
          loadConsultList()
        } else {
          ElMessage.error(res.msg || '申请删除失败')
        }
      } catch (error) {
        console.error('删除申请异常:', error)
        ElMessage.error('网络异常，删除申请失败')
      }
    })
    .catch(() => {
      // 取消操作
    })
}

// 拒绝此律师（从编辑弹框）
const handleRejectLawyer = () => {
  if (!currentEditItem.value) return

  ElMessageBox.confirm(`确定要拒绝此律师吗？`, '拒绝确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        // 构建请求数据
        const requestData = {
          id: currentEditItem.value.id,
          userId: currentEditItem.value.userId,
          lawyerId: currentEditItem.value.lawyerId,
          consultType: currentEditItem.value.consultType,
          title: currentEditItem.value.title,
          description: currentEditItem.value.description,
          applyTime: currentEditItem.value.applyTime,
          applyStatus: 2, // 0: 待处理, 1: 已接受, 2: 已拒绝
          responseContent: currentEditItem.value.responseContent,
          responseTime: currentEditItem.value.responseTime,
          isResolved: currentEditItem.value.isResolved,
          createTime: currentEditItem.value.createTime,
          updateTime: currentEditItem.value.updateTime,
          lawyerUserId: currentEditItem.value.lawyerUserId,
          isPublicHelp: currentEditItem.value.isPublicHelp,
          images: currentEditItem.value.images || [],
        }

        // 调用后端接口
        const res = await cancelConsultApply(requestData)
        if (res.code === 200) {
          ElMessage.success('拒绝成功')
          // 关闭弹框
          addDialogVisible.value = false
          // 刷新列表
          showMyApplications()
          // 刷新公共求助列表
          loadConsultList()
        } else {
          ElMessage.error(res.msg || '拒绝失败')
        }
      } catch (error) {
        console.error('拒绝律师失败:', error)
        ElMessage.error('网络异常，拒绝失败')
      }
    })
    .catch(() => {
      // 取消操作
    })
}

// 拒绝此律师（从列表）
const rejectLawyerFromList = (item) => {
  ElMessageBox.confirm(`确定要拒绝此律师吗？`, '拒绝确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        // 构建请求数据
        const requestData = {
          id: item.id,
          userId: item.userId,
          lawyerId: item.lawyerId,
          consultType: item.consultType,
          title: item.title,
          description: item.description,
          applyTime: item.applyTime,
          applyStatus: 2, // 0: 待处理, 1: 已接受, 2: 已拒绝
          responseContent: item.responseContent,
          responseTime: item.responseTime,
          isResolved: item.isResolved,
          createTime: item.createTime,
          updateTime: item.updateTime,
          lawyerUserId: item.lawyerUserId,
          isPublicHelp: item.isPublicHelp,
          images: item.images || [],
        }

        // 调用后端接口
        const res = await cancelConsultApply(requestData)
        if (res.code === 200) {
          ElMessage.success('拒绝成功')
          // 刷新列表
          showMyApplications()
          // 刷新公共求助列表
          loadConsultList()
        } else {
          ElMessage.error(res.msg || '拒绝失败')
        }
      } catch (error) {
        console.error('拒绝律师失败:', error)
        ElMessage.error('网络异常，拒绝失败')
      }
    })
    .catch(() => {
      // 取消操作
    })
}

// 页面加载时获取数据
onMounted(() => {
  loadConsultList()
})
</script>

<style scoped>
.apply-help-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px 0;
  border-bottom: 1px solid #eaeaea;
}

.page-header h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  font-size: 16px;
  color: #606266;
}

.add-button-section {
  margin-bottom: 30px;
  text-align: right;
}

.my-applications-list {
  max-height: 600px;
  overflow-y: auto;
}

.apply-detail {
  .mb-4 {
    margin-bottom: 20px;
  }

  .detail-item {
    margin-bottom: 12px;
    display: flex;
    align-items: flex-start;
  }

  .detail-label {
    width: 100px;
    font-weight: 500;
    color: #606266;
  }

  .detail-value {
    flex: 1;
    color: #303133;
    line-height: 1.5;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.publish-card,
.list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.list-count {
  font-size: 14px;
  font-weight: normal;
  color: #909399;
}

.search-filter {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.consult-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.consult-item {
  cursor: pointer;
  transition: all 0.3s;
}

.consult-item:hover {
  transform: translateY(-5px);
}

.consult-header {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 10px;
}

.consult-title {
  flex: 1;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin: 0;
  line-height: 1.4;
}

.consult-status {
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.status-pending {
  background-color: #f0f9ff;
  color: #409eff;
}

.status-accepted {
  background-color: #f0f9eb;
  color: #67c23a;
}

.status-rejected {
  background-color: #fef0f0;
  color: #f56c6c;
}

.consult-content {
  margin-bottom: 15px;
}

.consult-description {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 10px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.consult-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  position: relative;
  margin-top: 10px;
}

.consult-image-item {
  width: 80px;
  height: 80px;
  border-radius: 4px;
}

.image-count {
  width: 80px;
  height: 80px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-size: 16px;
  font-weight: bold;
}

.consult-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
  color: #909399;
  font-size: 13px;
}

.consult-time {
  display: flex;
  align-items: center;
  gap: 5px;
}

.consult-actions {
  display: flex;
  gap: 10px;
}

.pagination-area {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: block;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .consult-list {
    grid-template-columns: 1fr;
  }

  .search-filter {
    flex-direction: column;
    align-items: stretch;
  }

  .search-filter .el-input,
  .search-filter .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }
}
</style>
