<template>
  <div class="home-container">
    <p v-if="$route.query.noauth === '1'" style="color: red; margin-top: 20px">
      ⚠️ 您没有权限访问律师工作台，需要先申请成为律师
    </p>

    <!-- 右上角固定按钮 -->
    <div class="fixed-buttons">
      <el-button
        v-if="isLawyerUser"
        type="primary"
        size="large"
        class="publish-btn"
        @click="showPublishCase"
      >
        <el-icon><Plus /></el-icon>
        发布律师案例
      </el-button>
      <el-button
        v-if="isLawyerUser"
        type="warning"
        size="large"
        class="edit-btn"
        @click="showEditCaseList"
      >
        <el-icon><Edit /></el-icon>
        修改案例
      </el-button>
    </div>

    <!-- 搜索筛选区域 -->
    <div class="search-area">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索案例标题..."
        clearable
        style="width: 300px"
        @clear="loadCases"
        @keyup.enter="loadCases"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-select
        v-model="searchType"
        placeholder="案例类型"
        clearable
        style="width: 150px; margin-left: 10px"
        @change="loadCases"
      >
        <el-option label="全部类型" value="" />
        <el-option v-for="tag in expertiseOptions" :key="tag" :label="tag" :value="tag" />
      </el-select>

      <el-button type="primary" @click="loadCases" style="margin-left: 10px">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
    </div>

    <!-- 案例列表展示 -->
    <div class="case-list">
      <el-card
        v-for="item in caseList"
        :key="item.id"
        class="case-card"
        shadow="hover"
        @click="showCaseDetail(item)"
      >
        <template #header>
          <div class="card-header">
            <span class="case-type-tag">{{ item.caseType }}</span>
            <span class="case-title">{{ item.title }}</span>
          </div>
        </template>

        <div class="case-content">
          <p class="case-description">{{ item.description }}</p>

          <div v-if="item.images && item.images.length > 0" class="case-images">
            <el-image
              v-for="(img, index) in item.images.slice(0, 3)"
              :key="index"
              :src="img.imageUrl"
              :preview-src-list="[img.imageUrl]"
              class="case-image-item"
              fit="cover"
            />
            <div v-if="item.images.length > 3" class="image-count">
              +{{ item.images.length - 3 }}
            </div>
          </div>
        </div>

        <div class="case-footer">
          <div class="case-result">
            <el-icon><DocumentChecked /></el-icon>
            <span>{{ item.result }}</span>
          </div>
          <div class="case-time">
            <el-icon><Clock /></el-icon>
            <span>{{ formatDate(item.createTime) }}</span>
          </div>
        </div>
      </el-card>

      <!-- 空状态 -->
      <el-empty v-if="caseList.length === 0 && !loading" description="暂无案例数据" />
    </div>

    <!-- 分页 -->
    <div class="pagination-area">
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

    <!-- 案例详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="案例详情"
      width="800px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div v-if="currentCase" class="case-detail">
        <div class="detail-header">
          <el-tag size="large">{{ currentCase.caseType }}</el-tag>
          <h2>{{ currentCase.title }}</h2>
        </div>

        <el-divider />

        <div class="detail-section">
          <h3>案例描述</h3>
          <p class="detail-text">{{ currentCase.description }}</p>
        </div>

        <div class="detail-section">
          <h3>处理结果</h3>
          <p class="detail-text result-text">{{ currentCase.result }}</p>
        </div>

        <div v-if="currentCase.images && currentCase.images.length > 0" class="detail-section">
          <h3>相关图片</h3>
          <div class="detail-images">
            <el-image
              v-for="(img, index) in currentCase.images"
              :key="index"
              :src="img.imageUrl"
              :preview-src-list="currentCase.images.map((i) => i.imageUrl)"
              class="detail-image-item"
              fit="cover"
            />
          </div>
        </div>

        <!-- 律师信息 -->
        <div v-if="currentLawyer" class="detail-section">
          <h3>律师信息</h3>
          <div class="lawyer-info">
            <div class="lawyer-avatar">
              <el-avatar :size="80" :src="currentLawyer.avatarUrl || ''">
                {{ (currentLawyer.lawyerName || '律师').charAt(0) }}
              </el-avatar>
            </div>
            <div class="lawyer-details">
              <div class="lawyer-name-row">
                <div class="lawyer-name">{{ currentLawyer.lawyerName || '未知律师' }}</div>
                <el-button
                  type="primary"
                  size="small"
                  @click="connectLawyer(currentLawyer)"
                  :disabled="!currentLawyer.userId"
                >
                  <el-icon><ChatLineRound /></el-icon>
                  联系律师
                </el-button>
              </div>
              <div class="lawyer-meta">
                <span v-if="currentLawyer.contactInfo" class="meta-item">
                  <el-icon><Phone /></el-icon>
                  {{ currentLawyer.contactInfo }}
                </span>
                <span v-if="currentLawyer.lawFirm" class="meta-item">
                  <el-icon><OfficeBuilding /></el-icon>
                  {{ currentLawyer.lawFirm }}
                </span>
                <span v-if="currentLawyer.area" class="meta-item">
                  <el-icon><Position /></el-icon>
                  {{ currentLawyer.area }}
                </span>
                <span v-if="currentLawyer.practiceYear" class="meta-item">
                  <el-icon><Timer /></el-icon>
                  执业{{ currentLawyer.practiceYear }}年
                </span>
              </div>
              <div class="lawyer-rating" v-if="currentLawyer.rating">
                <strong>评分：</strong>
                <el-rate v-model="currentLawyer.rating" :max="10" disabled show-score />
                <span class="review-count" v-if="currentLawyer.reviewCount"
                  >({{ currentLawyer.reviewCount }}条评价)</span
                >
              </div>
              <div class="lawyer-specialty" v-if="currentLawyer.expertise">
                <strong>专业领域：</strong>
                <el-tag
                  v-for="(item, index) in currentLawyer.expertise.split(',')"
                  :key="index"
                  size="small"
                  style="margin-right: 5px"
                >
                  {{ item }}
                </el-tag>
              </div>
              <div class="lawyer-introduction" v-if="currentLawyer.introduction">
                <strong>个人简介：</strong>{{ currentLawyer.introduction }}
              </div>
              <div class="lawyer-id-card" v-if="currentLawyer.lawyerIdCard">
                <strong>身份证号：</strong>{{ currentLawyer.lawyerIdCard }}
              </div>
            </div>
          </div>
        </div>

        <div class="detail-footer">
          <span>创建时间：{{ formatDate(currentCase.createTime) }}</span>
          <span v-if="currentCase.updateTime !== currentCase.createTime">
            更新时间：{{ formatDate(currentCase.updateTime) }}
          </span>
        </div>
      </div>
    </el-dialog>

    <!-- 发布/修改案例弹窗（律师） -->
    <el-dialog
      v-model="caseDialogVisible"
      :title="selectedCase ? '修改律师案例' : '发布律师案例'"
      width="600px"
      append-to-body
      :close-on-click-modal="false"
      :before-close="handleDialogClose"
    >
      <el-form
        ref="caseFormRef"
        :model="caseForm"
        :rules="caseRules"
        label-width="100px"
        label-position="left"
      >
        <!-- 案例类型（可选可输入） -->
        <el-form-item label="案例类型" prop="caseType">
          <el-select
            v-model="caseForm.caseType"
            filterable
            allow-create
            default-first-option
            placeholder="请选择或输入案例类型"
            style="width: 100%"
          >
            <el-option v-for="tag in expertiseOptions" :key="tag" :label="tag" :value="tag" />
          </el-select>
          <span class="form-tip">可从列表选择或直接输入新类型</span>
        </el-form-item>

        <!-- 案例标题 -->
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="caseForm.title"
            placeholder="请输入案例标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <!-- 案例描述 -->
        <el-form-item label="案例描述" prop="description">
          <el-input
            v-model="caseForm.description"
            type="textarea"
            :rows="5"
            placeholder="请描述案例详情..."
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <!-- 处理结果 -->
        <el-form-item label="处理结果" prop="result">
          <el-input
            v-model="caseForm.result"
            type="textarea"
            :rows="3"
            placeholder="请描述案件处理结果"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <!-- 上传图片 -->
        <el-form-item label="上传图片" prop="images">
          <el-upload
            v-model:file-list="caseForm.images"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :on-change="handleCaseImageChange"
            :on-remove="handleCaseImageRemove"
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
          <el-button @click="caseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCase" :loading="submitLoading">
            {{ selectedCase ? '保存修改' : '提交' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改案例列表弹窗 -->
    <el-dialog
      v-model="editCaseListVisible"
      title="我的案例"
      width="800px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-table :data="lawyerCases" style="width: 100%">
        <el-table-column prop="caseType" label="案例类型" width="120" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editCase(scope.row)">
              <el-icon><Edit /></el-icon>
              修改
            </el-button>
            <el-button type="danger" size="small" @click="deleteCase(scope.row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
// import {
//   Phone,
//   Message,
//   User,
//   Timer,
//   OfficeBuilding,
//   Position,
//   Edit,
//   Delete,
//   ChatLineRound,
// } from '@element-plus/icons-vue'
// import { Search, Plus, Clock, DocumentChecked } from '@element-plus/icons-vue'
import {
  getLawyerCaseList,
  createLawyerCase,
  updateLawyerCase,
  getLawyerCaseDetail,
  deleteLawyerCase,
} from '@/api/lawyer-case'
import { getLawyerDetail } from '@/api/lawyer'
import { uploadAvatar } from '@/api/upload'

const router = useRouter()

const userStore = useUserStore()

// 计算属性：是否是律师
const isLawyerUser = computed(() => userStore.isLawyerUser())

// 列表相关
const caseList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索相关
const searchKeyword = ref('')
const searchType = ref('')

// 详情弹窗
const detailVisible = ref(false)
const currentCase = ref(null)
const currentLawyer = ref(null)
const lawyerLoading = ref(false)

// 弹窗相关
const caseDialogVisible = ref(false)
const caseFormRef = ref(null)
const submitLoading = ref(false)
const uploadLoading = ref(false)
const editCaseListVisible = ref(false)
const lawyerCases = ref([])
const selectedCase = ref(null)

// 咨询类型选项
const expertiseOptions = ref([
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
])

// 案例表单数据
const caseForm = reactive({
  caseType: '',
  title: '',
  description: '',
  result: '',
  images: [],
})

// 案例表单验证规则
const caseRules = {
  caseType: [
    { required: true, message: '请选择或输入案例类型', trigger: 'blur' },
    { min: 2, max: 20, message: '类型长度应在 2-20 个字符之间', trigger: 'blur' },
  ],
  title: [
    { required: true, message: '请输入案例标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度应在 5-100 个字符之间', trigger: 'blur' },
  ],
  description: [
    { required: true, message: '请输入案例描述', trigger: 'blur' },
    { min: 10, max: 1000, message: '描述长度应在 10-1000 个字符之间', trigger: 'blur' },
  ],
  result: [
    { required: true, message: '请输入处理结果', trigger: 'blur' },
    { min: 5, max: 500, message: '结果长度应在 5-500 个字符之间', trigger: 'blur' },
  ],
}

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

// 加载案例列表
const loadCases = async () => {
  try {
    loading.value = true

    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }

    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }

    if (searchType.value) {
      params.caseType = searchType.value
    }

    const res = await getLawyerCaseList(params)

    if (res.code === 200 && res.data) {
      // 如果后端返回的是分页对象
      if (res.data.list) {
        caseList.value = res.data.list || []
        total.value = res.data.total || 0
      } else if (Array.isArray(res.data)) {
        // 如果直接返回数组
        caseList.value = res.data
        total.value = res.data.length
      } else {
        caseList.value = []
        total.value = 0
      }
    } else {
      ElMessage.warning(res.msg || '加载案例失败')
      caseList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载案例异常:', error)
    ElMessage.error('网络异常，加载案例失败')
    caseList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  loadCases()
}

// 页码变化
const handleCurrentChange = (val) => {
  pageNum.value = val
  loadCases()
}

// 显示案例详情
const showCaseDetail = async (item) => {
  currentCase.value = item
  currentLawyer.value = null

  // 如果案例有律师ID，获取律师详情
  if (item.lawyerId) {
    try {
      lawyerLoading.value = true
      const res = await getLawyerDetail(item.lawyerId)
      if (res.code === 200 && res.data) {
        currentLawyer.value = res.data
      }
    } catch (error) {
      console.error('获取律师详情失败:', error)
    } finally {
      lawyerLoading.value = false
    }
  }

  detailVisible.value = true
}

// 显示发布案例弹窗（律师）
const showPublishCase = () => {
  selectedCase.value = null
  caseForm.caseType = ''
  caseForm.title = ''
  caseForm.description = ''
  caseForm.result = ''
  caseForm.images = []
  caseDialogVisible.value = true
}

// 显示修改案例列表
const showEditCaseList = async () => {
  try {
    const currentUser = userStore.userInfo
    if (!currentUser || !currentUser.id) {
      ElMessage.error('用户未登录，请先登录')
      return
    }

    // 获取当前律师的案例列表
    const res = await getLawyerCaseList({ lawyerId: currentUser.id })
    if (res.code === 200 && res.data) {
      // 根据API返回格式，res.data直接是案例数组
      lawyerCases.value = Array.isArray(res.data) ? res.data : res.data.list || []
      editCaseListVisible.value = true
    } else {
      ElMessage.error('获取案例列表失败')
    }
  } catch (error) {
    console.error('获取案例列表异常:', error)
    ElMessage.error('网络异常，获取案例列表失败')
  }
}

// 编辑案例
const editCase = async (caseItem) => {
  try {
    // 获取案例详情
    const res = await getLawyerCaseDetail(caseItem.id)
    if (res.code === 200 && res.data) {
      selectedCase.value = res.data
      // 填充表单数据
      caseForm.caseType = res.data.caseType
      caseForm.title = res.data.title
      caseForm.description = res.data.description
      caseForm.result = res.data.result

      // 处理图片回显，确保格式正确
      if (res.data.images && Array.isArray(res.data.images)) {
        caseForm.images = res.data.images.map((img) => ({
          name: img.imageName || img.name || `image_${Date.now()}`,
          url: img.imageUrl || img.url,
        }))
      } else {
        caseForm.images = []
      }

      editCaseListVisible.value = false
      caseDialogVisible.value = true
    } else {
      ElMessage.error('获取案例详情失败')
    }
  } catch (error) {
    console.error('获取案例详情异常:', error)
    ElMessage.error('网络异常，获取案例详情失败')
  }
}

// 删除案例
const deleteCase = (caseItem) => {
  ElMessageBox.confirm(`确定要删除案例"${caseItem.title}"吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        // 调用删除案例的API
        const res = await deleteLawyerCase(caseItem.id)
        if (res.code === 200) {
          ElMessage.success('案例删除成功')
          // 刷新案例列表
          showEditCaseList()
          // 刷新主列表
          loadCases()
        } else {
          ElMessage.error(res.msg || '案例删除失败')
        }
      } catch (error) {
        console.error('删除案例异常:', error)
        ElMessage.error('网络异常，删除案例失败')
      }
    })
    .catch(() => {
      // 取消删除
    })
}

// 联系律师
const connectLawyer = (lawyer) => {
  if (lawyer.userId) {
    // 跳转到联系律师页面，并携带律师的userId
    router.push({
      path: '/connectLawyer',
      query: {
        user_id: lawyer.userId,
      },
    })
  } else {
    ElMessage.warning('该律师暂无联系信息')
  }
}

// 案例图片变化处理
const handleCaseImageChange = async (file, fileList) => {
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

      caseForm.images = updatedList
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

// 案例图片移除处理
const handleCaseImageRemove = (file, fileList) => {
  caseForm.images = fileList
}

// 提交案例
const submitCase = async () => {
  if (!caseFormRef.value) return

  await caseFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      // 获取当前律师信息
      const currentUser = userStore.userInfo
      if (!currentUser || !currentUser.id) {
        ElMessage.error('用户未登录，请先登录')
        return
      }

      // 构建提交数据
      const submitData = {
        lawyerId: currentUser.lawyerId || currentUser.id, // 使用律师ID，如果没有则使用用户ID
        sysUserInfoId: currentUser.id, // 律师对应的用户ID
        caseType: caseForm.caseType,
        title: caseForm.title,
        description: caseForm.description,
        result: caseForm.result,
        images: caseForm.images.map((img, index) => ({
          imageName: img.name,
          imageUrl: img.url, // 只使用上传后返回的URL
          sort: index + 1,
        })),
      }

      console.log('提交案例数据：', submitData)

      let res
      if (selectedCase.value) {
        // 修改案例
        submitData.id = selectedCase.value.id
        res = await updateLawyerCase(submitData)
      } else {
        // 新增案例
        res = await createLawyerCase(submitData)
      }

      if (res.code === 200) {
        ElMessage.success(selectedCase.value ? '案例修改成功' : '案例发布成功')
        caseDialogVisible.value = false
        loadCases() // 刷新列表
      } else {
        ElMessage.error(res.msg || (selectedCase.value ? '案例修改失败' : '案例发布失败'))
      }

      submitLoading.value = false
    } catch (error) {
      console.error('提交案例异常:', error)
      ElMessage.error('网络异常，' + (selectedCase.value ? '修改案例' : '发布案例') + '失败')
      submitLoading.value = false
    }
  })
}

// 关闭弹窗
const handleDialogClose = (done) => {
  done()
  setTimeout(() => {
    if (caseFormRef.value) {
      caseFormRef.value.resetFields()
    }
  }, 100)
}

// 页面加载时获取数据
onMounted(() => {
  loadCases()
})
</script>

<style scoped>
.home-container {
  position: relative;
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

/* 右上角固定按钮 */
.fixed-buttons {
  position: fixed;
  top: 150px;
  right: 30px;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.publish-btn,
.edit-btn {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* 搜索区域 */
.search-area {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

/* 案例列表 */
.case-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.case-card {
  cursor: pointer;
  transition: all 0.3s;
}

.case-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.case-type-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: bold;
}

.case-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.case-content {
  margin-bottom: 15px;
}

.case-description {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.case-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  position: relative;
}

.case-image-item {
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

.case-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
  font-size: 13px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.case-result {
  display: flex;
  align-items: center;
  gap: 5px;
  flex: 1;
  overflow: hidden;
}

.case-result span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.case-time {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-shrink: 0;
}

/* 分页区域 */
.pagination-area {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 案例详情弹窗 */
.case-detail {
  padding: 10px;
}

.detail-header {
  text-align: center;
  margin-bottom: 20px;
}

.detail-header h2 {
  margin-top: 10px;
  color: #303133;
}

.detail-section {
  margin-bottom: 25px;
}

.detail-section h3 {
  color: #303133;
  margin-bottom: 10px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.detail-text {
  color: #606266;
  line-height: 1.8;
  font-size: 14px;
  text-align: justify;
}

.result-text {
  background: #f0f9ff;
  padding: 15px;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

.detail-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 15px;
}

.detail-image-item {
  width: 100%;
  height: 150px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 律师信息样式 */
.lawyer-info {
  display: flex;
  gap: 20px;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
}

.lawyer-avatar {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
}

.lawyer-details {
  flex: 1;
}

.lawyer-name-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.lawyer-name {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.lawyer-name-row .el-button {
  margin-left: 10px;
}

.lawyer-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  color: #606266;
  font-size: 14px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.lawyer-rating {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-count {
  color: #909399;
  font-size: 13px;
}

.lawyer-specialty {
  margin-bottom: 10px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.lawyer-specialty strong {
  flex-shrink: 0;
}

.lawyer-introduction,
.lawyer-id-card {
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

.lawyer-id-card {
  color: #909399;
  font-size: 13px;
}

.detail-footer {
  margin-top: 30px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  color: #909399;
  font-size: 13px;
}

/* 弹窗底部按钮右对齐 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 表单项提示文字 */
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: block;
}

/* 图片上传样式调整 */
:deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .case-list {
    grid-template-columns: 1fr;
  }

  .search-area {
    flex-wrap: wrap;
    gap: 10px;
  }

  .search-area .el-input,
  .search-area .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }
}
</style>
