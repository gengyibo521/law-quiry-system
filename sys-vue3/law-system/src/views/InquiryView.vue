<template>
  <div class="lawyer-page container">
    <!-- 查询条件区域 -->
    <div class="query-box">
      <div class="query-form">
        <el-form :inline="true" :model="queryForm" class="query-form">
          <el-form-item label="执业地区">
            <el-input v-model="queryForm.area" placeholder="请输入地区" style="width: 160px" />
          </el-form-item>
          <el-form-item label="擅长领域">
            <el-input v-model="queryForm.expertise" placeholder="请输入专长" style="width: 160px" />
          </el-form-item>
          <el-form-item label="律师事务所">
            <el-input v-model="queryForm.lawFirm" placeholder="请输入律所" style="width: 180px" />
          </el-form-item>
          <el-form-item label="排序字段">
            <el-select v-model="queryForm.sortField" placeholder="请选择" style="width: 140px">
              <el-option label="执业年限" value="practiceYear" />
              <el-option label="评分" value="rating" />
              <el-option label="评价数" value="reviewCount" />
            </el-select>
          </el-form-item>
          <el-form-item label="排序方式">
            <el-select v-model="queryForm.sortType" style="width: 120px">
              <el-option label="降序" value="desc" />
              <el-option label="升序" value="asc" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="onSearch" :loading="searchLoading">查询</el-button>
            <el-button @click="onReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <!-- 双栏卡片列表 -->
    <div class="list-container">
      <el-skeleton v-if="searchLoading" :rows="6" animated style="width: 100%" />
      <div class="card-grid" v-else>
        <div class="card-item" v-for="item in lawyerList" :key="item.id">
          <div class="card">
            <div class="card-header">
              <el-avatar :src="item.avatarUrl" size="60" />
              <div class="info">
                <h4>{{ item.lawyerName }}</h4>
                <el-tag type="primary" size="small">{{ item.lawFirm }}</el-tag>
                <div class="area">{{ item.area }}</div>
              </div>

              <!-- 在线联系按钮 -->
              <el-button
                type="success"
                size="small"
                class="contact-btn"
                @click="goToChat(item.userId)"
              >
                <el-icon><ChatDotRound /></el-icon>
                在线联系
              </el-button>
            </div>
            <div class="card-body">
              <div class="row">
                <span>执业年限：{{ item.practiceYear }} 年</span>
                <span>评分：{{ item.rating }}（{{ item.reviewCount }} 条评价）</span>
              </div>
              <div class="expertise">
                <!-- 修改后 -->
                <el-tag
                  v-for="tag in (item.expertise || '').split(',')"
                  :key="tag"
                  size="small"
                  style="margin-right: 4px"
                  >{{ tag }}</el-tag
                >
              </div>
              <div class="intro">{{ item.introduction }}</div>
            </div>
            <div class="card-footer">
              <el-button
                type="primary"
                size="small"
                @click="showDetail(item)"
                :loading="detailLoading"
                >查看详情</el-button
              >
              <el-button type="warning" size="small" @click="showConsultForm(item)"
                >申请帮助</el-button
              >
              <el-button
                type="info"
                size="small"
                @click="goToAILawyerHelper(item.id, item.userId, item.avatarUrl, item.lawyerName)"
                >联系律师AI助手</el-button
              >
              <span class="phone">{{ item.contactInfo }}</span>
            </div>
          </div>
        </div>
        <!-- 空数据提示 -->
        <div v-if="lawyerList.length === 0" class="empty-tip">
          <el-empty description="暂无律师数据" />
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-box" v-if="!searchLoading && lawyerList.length > 0">
      <el-pagination
        v-model:current-page="pageInfo.current"
        v-model:page-size="pageInfo.size"
        :total="pageInfo.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="onSearch"
        @current-change="onSearch"
      />
    </div>

    <!-- 律师详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      title="律师详情"
      width="720px"
      append-to-body
      :close-on-click-modal="false"
      :before-close="handleDialogClose"
    >
      <el-skeleton v-if="detailLoading" :rows="8" animated style="width: 100%" />
      <div class="lawyer-detail" v-else>
        <div class="lawyer-header">
          <el-avatar :src="currentDetail.avatarUrl" size="80" />
          <div class="header-info">
            <h3>{{ currentDetail.lawyerName }}</h3>
            <el-tag type="success">{{ currentDetail.lawFirm }}</el-tag>
            <div class="area">执业地区：{{ currentDetail.area }}</div>
            <div class="practice-year">执业年限：{{ currentDetail.practiceYear }} 年</div>
          </div>
          <div class="rating-box">
            <div class="score">{{ currentDetail.rating }}</div>
            <div class="star">
              <el-rate v-model="currentDetail.rating" disabled />
            </div>
            <div class="count">评价 {{ currentDetail.reviewCount }} 条</div>
          </div>
        </div>

        <div class="section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div><label>联系电话：</label>{{ currentDetail.contactInfo }}</div>
            <div><label>身份证号：</label>{{ currentDetail.lawyerIdCard }}</div>
            <div>
              <label>擅长领域：</label>
              <!-- 修改后 -->
              <el-tag
                v-for="tag in (currentDetail.expertise || '').split(',')"
                :key="tag"
                class="tag"
                >{{ tag }}</el-tag
              >
            </div>
          </div>
        </div>

        <div class="section">
          <div class="section-title">个人简介</div>
          <div class="introduction">{{ currentDetail.introduction }}</div>
        </div>

        <div class="section" v-if="currentDetail.experience && currentDetail.experience.length">
          <div class="section-title">执业/教育经历</div>
          <div class="timeline">
            <div v-for="item in currentDetail.experience" :key="item.id" class="timeline-item">
              <div class="time">{{ item.startTime }} - {{ item.endTime }}</div>
              <div class="content">{{ item.experienceContent }}</div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 咨询申请弹窗 -->
    <el-dialog
      v-model="consultDialogVisible"
      title="申请法律咨询"
      width="600px"
      append-to-body
      :close-on-click-modal="false"
      :before-close="handleConsultDialogClose"
    >
      <el-form
        ref="consultFormRef"
        :model="consultForm"
        :rules="consultRules"
        label-width="100px"
        label-position="left"
      >
        <!-- 律师信息展示区域 -->
        <div class="lawyer-info-box">
          <div class="lawyer-info-header">
            <el-avatar :src="selectedLawyer.avatarUrl" size="60" />
            <div class="lawyer-info-content">
              <h4>{{ selectedLawyer.lawyerName }}</h4>
              <div class="lawyer-firm">{{ selectedLawyer.lawFirm }}</div>
              <div class="lawyer-area">{{ selectedLawyer.area }}</div>
            </div>
          </div>
        </div>

        <!-- 咨询类型（多选） -->
        <el-form-item label="咨询类型" prop="consultType">
          <el-select
            v-model="consultForm.consultType"
            multiple
            collapse-tags
            collapse-tags-tooltip
            placeholder="请选择咨询类型"
            style="width: 100%"
            max-collapse-tags="3"
          >
            <el-option v-for="tag in expertiseOptions" :key="tag" :label="tag" :value="tag" />
          </el-select>
        </el-form-item>

        <!-- 咨询标题 -->
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="consultForm.title"
            placeholder="请输入咨询标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <!-- 问题描述 -->
        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="consultForm.description"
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
            v-model:file-list="consultForm.images"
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
          <el-button @click="consultDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitConsultApply" :loading="submitLoading">
            提交申请
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElEmpty } from 'element-plus'
// 引入列表接口
import { getLawyerList } from '@/api/lawyer'
import ragApi from '@/api/rag'
// 引入详情接口
import { getLawyerDetail } from '@/api/user/user'
// 引入咨询申请接口
import { submitConsultApply as apiSubmitConsultApply } from '@/api/user/user'
// 引入上传接口
import { uploadAvatar } from '@/api/upload'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
// 计算属性：当前登录用户是否是律师
// const isLawyerUser = computed(() => userStore.isLawyerUser())
// 加载状态
const searchLoading = ref(false) // 列表查询加载
const detailLoading = ref(false) // 详情查询加载
const submitLoading = ref(false) // 提交申请加载
// 弹窗
const dialogVisible = ref(false)
const consultDialogVisible = ref(false)
const currentDetail = ref({})
const selectedLawyer = ref({})
// 咨询表单引用
const consultFormRef = ref(null)
// 查询表单（匹配 LawyerQueryDTO）
const queryForm = reactive({
  area: '',
  expertise: '',
  lawFirm: '',
  sortField: 'practiceYear',
  sortType: 'desc',
})
// 分页信息
const pageInfo = reactive({
  current: 1,
  size: 10,
  total: 0,
})
// 律师列表数据
const lawyerList = ref([])
// 咨询表单数据
const consultForm = reactive({
  userId: null, // 当前用户 ID
  lawyerId: null, // 律师 ID
  consultType: [], // 咨询类型（数组）
  title: '', // 标题
  description: '', // 描述
  images: [], // 图片
})

// 上传加载状态
const uploadLoading = ref(false)

// 咨询表单验证规则
const consultRules = {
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
// 咨询类型选项（从律师的 expertise 提取）
const expertiseOptions = ref([])

// 核心查询方法：拼接参数调用列表接口
const onSearch = async () => {
  try {
    searchLoading.value = true
    // 拼接分页 + 查询参数，符合后端接收规范
    const params = {
      page: pageInfo.current,
      size: pageInfo.size,
      ...queryForm,
    }
    console.log('查询参数：', params)
    // 调用列表接口
    const res = await getLawyerList(params)
    if (res.code === 200) {
      lawyerList.value = res.data.list || []
      // 更新分页信息
      pageInfo.total = res.data.total || 0
      pageInfo.current = res.data.current || 1
      pageInfo.size = res.data.size || 10
    } else {
      ElMessage.error(res.msg || '获取律师列表失败')
      lawyerList.value = []
    }
  } catch (error) {
    console.error('查询律师列表异常：', error)
    ElMessage.error('网络异常，获取律师列表失败')
    lawyerList.value = []
  } finally {
    searchLoading.value = false
  }
}

// 重置方法：重置表单 + 重新查询
const onReset = () => {
  // 重置查询表单为初始值
  queryForm.area = ''
  queryForm.expertise = ''
  queryForm.lawFirm = ''
  queryForm.sortField = 'practiceYear'
  queryForm.sortType = 'desc'
  // 重置分页为第一页
  pageInfo.current = 1
  // 重新获取数据
  onSearch()
}

// 查看详情：调用详情接口，传入 lawyerId
const showDetail = async (item) => {
  if (!item?.id) {
    ElMessage.warning('律师 ID 不存在，无法查看详情')
    return
  }
  try {
    detailLoading.value = true
    // 调用详情接口，传入 item.id（lawyerId）
    const res = await getLawyerDetail(item.id)
    if (res.code === 200) {
      currentDetail.value = res.data || {}
      dialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取律师详情失败')
    }
  } catch (error) {
    console.error('查询律师详情异常：', error)
    ElMessage.error('网络异常，获取律师详情失败')
  } finally {
    detailLoading.value = false
  }
}

// 显示咨询申请表单
const showConsultForm = async (item) => {
  if (!item?.id) {
    ElMessage.warning('律师 ID 不存在，无法申请帮助')
    return
  }

  // 设置选中的律师信息
  selectedLawyer.value = item

  // 重置表单
  consultForm.lawyerId = item.id
  consultForm.consultType = []
  consultForm.title = ''
  consultForm.description = ''
  consultForm.images = []

  // 提取该律师的擅长领域作为选项
  if (item.expertise) {
    expertiseOptions.value = item.expertise.split(',').filter((tag) => tag.trim())
  } else {
    expertiseOptions.value = []
  }

  // 打开弹窗
  consultDialogVisible.value = true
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

      consultForm.images = updatedList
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
  consultForm.images = fileList
}

// 提交咨询申请
const submitConsultApply = async () => {
  if (!consultFormRef.value) return

  await consultFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      // 获取当前登录用户 ID
      const currentUserId = userStore.userInfo?.id
      if (!currentUserId) {
        ElMessage.error('用户未登录，请先登录')
        return
      }

      // 构建提交数据，符合后端 UserConsultApply 实体要求
      const now = new Date()
      const submitData = {
        userId: currentUserId, // 关联 sys_user_info 用户 ID
        lawyerId: consultForm.lawyerId, // 关联 lawyer_detail 律师 ID
        consultType: consultForm.consultType.join(','), // 咨询类型：劳动纠纷/合同纠纷等（数组转字符串）
        title: consultForm.title, // 咨询标题
        description: consultForm.description, // 问题描述详情
        applyTime: now.toISOString(), // 申请提交时间（ISO-8601 格式：2026-03-20T15:07:00.000Z）
        applyStatus: 1, // 申请状态：0-待处理（1-已接受，2-已拒绝）
        isResolved: 0, // 是否解决：0-未解决，1-已解决
        lawyerUserId: selectedLawyer.value.userId || 0,
        isPublicHelp: 0, // 是否公共求助
        images: consultForm.images.map((img, index) => ({
          bizType: 'help', // 业务类型
          legalHelpId: 0, // 法律帮助 ID，后端会自动生成
          imageName: img.name, // 图片名称
          imageUrl: img.url, // 图片 URL
          sort: index + 1, // 排序
          createTime: now.toISOString(), // 创建时间
        })),
      }

      console.log('提交咨询申请数据：', submitData)

      // 调用接口
      const res = await apiSubmitConsultApply(submitData)

      if (res.code === 200) {
        ElMessage.success('申请提交成功，等待律师回复')
        consultDialogVisible.value = false
        // 可选：跳转到咨询列表页或刷新页面
      } else {
        ElMessage.error(res.msg || '提交申请失败')
      }
    } catch (error) {
      console.error('提交咨询申请异常：', error)
      ElMessage.error('网络异常，提交申请失败')
    } finally {
      submitLoading.value = false
    }
  })
}
// // 关闭弹窗重置详情数据
// const handleDialogClose = () => {
//   currentDetail.value = {}
//   dialogVisible.value = false
// }
// 修改后
const handleDialogClose = (done) => {
  // 先执行弹窗关闭回调（核心：必须调用 done()）
  done()
  // 延迟重置数据，避免 DOM 未销毁时读取空值报错
  setTimeout(() => {
    currentDetail.value = {}
  }, 100)
}

// 关闭咨询申请弹窗
const handleConsultDialogClose = (done) => {
  done()
  setTimeout(() => {
    if (consultFormRef.value) {
      consultFormRef.value.resetFields()
    }
    selectedLawyer.value = {}
    expertiseOptions.value = []
  }, 100)
}

// 页面挂载后初始化查询
onMounted(() => {
  onSearch()
})
// 跳转到联系律师聊天页面
const goToChat = (userId) => {
  if (!userId) {
    ElMessage.warning('律师用户 ID 不存在，无法联系')
    return
  }
  router.push({
    path: '/connectLawyer',
    query: { user_id: userId },
  })
}

// 跳转到律师AI助手页面
const goToAILawyerHelper = async (lawyerId, lawyerUserId, avatarUrl, lawyerName) => {
  try {
    // 调用接口检查律师是否有自定义提示词
    const res = await ragApi.hasCustomPrompt(lawyerId)
    if (res.code === 200 && res.data) {
      // 有自定义提示词，跳转到AI助手页面
      router.push({
        path: '/AILawyerHelper',
        query: {
          lawyerId: lawyerId,
          lawyerUserId: lawyerUserId,
          avatarUrl: avatarUrl,
          lawyerName: lawyerName,
        },
      })
    } else {
      // 没有自定义提示词，提示用户
      ElMessage.warning('该律师暂未创建AI律师助手')
    }
  } catch (error) {
    console.error('检查律师自定义提示词异常：', error)
    ElMessage.error('网络异常，请稍后重试')
  }
}
</script>

<style scoped>
.container {
  max-width: 1400px;
  margin: 30px auto;
  padding: 0 20px;
}
/* 查询表单 */
.query-box {
  background: #f7f8fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 24px;
}
/* 双栏卡片 */
.list-container {
  margin-bottom: 24px;
  min-height: 400px;
}
.card-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}
/* 空数据样式 */
.empty-tip {
  grid-column: 1 / 3;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 0;
}
.card-item {
  min-width: 0;
}
.card {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 16px;
  background: #fff;
  height: 100%;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
}
/* 卡片 hover 效果提升交互 */
.card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: #c9e2ff;
}
.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  position: relative;
  padding-right: 90px; /* 为右上角按钮预留空间 */
}
.card-header .info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
}
.card-header .area {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
.contact-btn {
  position: absolute;
  top: 50%;
  right: 0;
  transform: translateY(-50%);
  padding: 6px 12px;
  font-size: 12px;
  height: auto;
}
.card-body {
  flex: 1;
  font-size: 14px;
  color: #333;
}
.card-body .row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  color: #666;
}
.expertise {
  margin-bottom: 8px;
}
.intro {
  line-height: 1.5;
  color: #555;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #eee;
  gap: 8px;
}
.phone {
  color: #409eff;
  font-weight: 500;
  font-size: 14px;
}
/* 分页 */
.pagination-box {
  text-align: right;
  padding: 10px 0;
}
/* 详情样式 */
.lawyer-detail {
  color: #333;
  line-height: 1.6;
}
.lawyer-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}
.header-info {
  flex: 1;
}
.header-info h3 {
  font-size: 22px;
  margin: 0 0 8px 0;
  font-weight: 600;
}
.area,
.practice-year {
  margin-top: 4px;
  color: #666;
  font-size: 14px;
}
.rating-box {
  text-align: center;
  min-width: 80px;
}
.score {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b35;
}
.count {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
.section {
  margin-bottom: 24px;
}
.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #222;
  border-left: 4px solid #409eff;
  padding-left: 8px;
}
.info-grid {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
}
.info-grid label {
  color: #666;
  font-weight: normal;
  margin-right: 4px;
}
.tag {
  margin-right: 6px;
  margin-bottom: 4px;
}
.introduction {
  padding: 12px;
  background: #f9f9f9;
  border-radius: 8px;
  color: #444;
  line-height: 1.6;
  font-size: 14px;
}
.timeline {
  padding-left: 8px;
}
.timeline-item {
  margin-bottom: 16px;
  position: relative;
  padding-left: 16px;
  border-left: 2px solid #409eff;
}
.timeline-item::before {
  content: '';
  position: absolute;
  left: -6px;
  top: 0;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #409eff;
}
.timeline-item .time {
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}
.timeline-item .content {
  color: #333;
  line-height: 1.5;
  font-size: 14px;
}

/* 骨架屏适配 */
:deep(.el-skeleton) {
  border-radius: 8px;
}

/* 咨询申请表单的律师信息展示框 */
.lawyer-info-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.lawyer-info-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.lawyer-info-content h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.lawyer-firm {
  font-size: 13px;
  color: #666;
  margin-bottom: 2px;
}

.lawyer-area {
  font-size: 12px;
  color: #999;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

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
</style>
