<template>
  <div class="be-lawyer-container">
    <!-- 顶部标题 -->
    <div class="page-header">
      <h1 class="page-title">申请成为律师</h1>
      <p class="page-subtitle">专业认证，开启您的法律咨询服务之旅</p>
    </div>

    <!-- 选项卡切换 -->
    <el-tabs v-model="activeTab" class="lawyer-tabs" type="border-card">
      <!-- 在线申请 -->
      <el-tab-pane label="在线申请" name="apply">
        <div class="apply-section">
          <el-alert title="申请须知" type="info" :closable="false" show-icon class="notice-alert">
            <template #title>
              <div class="notice-content">
                <p>尊敬的律师，您好！申请成为认证律师需要填写以下信息：</p>
                <ul>
                  <li>请确保填写的信息真实有效，后续会有专人审核</li>
                  <li><strong>必填项</strong>包括：基本信息、执业信息、擅长领域</li>
                  <li><strong>可选项</strong>：个人简介、工作经历（有助于提升通过率）</li>
                  <li>审核周期一般为 1-3 个工作日</li>
                </ul>
              </div>
            </template>
          </el-alert>

          <el-form
            ref="applyFormRef"
            :model="applyForm"
            :rules="applyRules"
            label-width="140px"
            class="apply-form"
          >
            <!-- 第一部分：基本信息 -->
            <div class="form-section">
              <h3 class="section-title">📋 基本信息</h3>

              <el-form-item label="律师姓名" prop="lawyerName">
                <el-input
                  v-model="applyForm.lawyerName"
                  placeholder="请输入您的真实姓名"
                  clearable
                />
              </el-form-item>

              <el-form-item label="身份证号" prop="lawyerIdCard">
                <el-input
                  v-model="applyForm.lawyerIdCard"
                  placeholder="请输入 18 位身份证号"
                  maxlength="18"
                  clearable
                />
              </el-form-item>

              <el-form-item label="头像照片" prop="avatarUrl">
                <el-upload
                  class="avatar-uploader"
                  :action="''"
                  :auto-upload="false"
                  :show-file-list="false"
                  :on-change="handleAvatarChange"
                >
                  <div class="avatar-upload-section">
                    <div v-if="applyForm.avatarUrl" class="avatar-preview">
                      <img :src="applyForm.avatarUrl" alt="头像预览" class="preview-img" />
                    </div>
                    <div v-else class="avatar-placeholder">
                      <el-icon class="avatar-icon"><Camera /></el-icon>
                      <span>点击上传头像</span>
                    </div>
                  </div>
                </el-upload>
              </el-form-item>

              <el-form-item label="联系电话" prop="contactInfo">
                <el-input
                  v-model="applyForm.contactInfo"
                  placeholder="请输入手机号码"
                  maxlength="11"
                  clearable
                />
              </el-form-item>
            </div>

            <!-- 第二部分：执业信息 -->
            <div class="form-section">
              <h3 class="section-title">⚖️ 执业信息</h3>

              <el-form-item label="所属律所" prop="lawFirm">
                <el-input
                  v-model="applyForm.lawFirm"
                  placeholder="请输入您所在的律师事务所全称"
                  clearable
                />
              </el-form-item>

              <el-form-item label="所在地区" prop="area">
                <el-input
                  v-model="applyForm.area"
                  placeholder="请输入执业地区，如：北京市朝阳区"
                  clearable
                />
              </el-form-item>

              <el-form-item label="执业年限" prop="practiceYear">
                <el-input-number
                  v-model="applyForm.practiceYear"
                  :min="0"
                  :max="50"
                  placeholder="请输入执业年限"
                  style="width: 100%"
                />
              </el-form-item>
            </div>

            <!-- 第三部分：专业领域 -->
            <div class="form-section">
              <h3 class="section-title">🎯 专业领域</h3>

              <el-form-item label="擅长领域" prop="expertise">
                <el-input
                  v-model="applyForm.expertise"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入擅长领域，多个领域用英文逗号分隔，如：婚姻家庭，遗产继承，合同纠纷"
                />
                <div v-if="expertiseTags.length > 0" class="expertise-tags">
                  <el-tag
                    v-for="(tag, index) in expertiseTags"
                    :key="index"
                    closable
                    @close="removeTag(index)"
                    class="tag-item"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
                <div class="tips">提示：请用英文逗号或中文逗号分隔不同领域</div>
              </el-form-item>

              <el-form-item label="个人简介" prop="introduction">
                <el-input
                  v-model="applyForm.introduction"
                  type="textarea"
                  :rows="6"
                  placeholder="请简要介绍您的执业经历、专业成就等（选填）"
                />
              </el-form-item>
            </div>

            <!-- 第四部分：工作经历 -->
            <div class="form-section">
              <h3 class="section-title">💼 工作经历</h3>
              <p class="section-desc">添加您的工作或执业经历，有助于提升审核通过率（选填）</p>

              <div class="experience-list">
                <div v-for="(exp, index) in experiences" :key="index" class="experience-item">
                  <div class="experience-header">
                    <span class="experience-time">
                      {{ exp.startTime }} 至 {{ exp.endTime || '至今' }}
                    </span>
                    <el-button type="danger" size="small" @click="removeExperience(index)">
                      删除
                    </el-button>
                  </div>
                  <div class="experience-content">{{ exp.experienceContent }}</div>
                </div>

                <el-button
                  v-if="!showExperienceForm"
                  type="primary"
                  plain
                  @click="showExperienceForm = true"
                  class="add-experience-btn"
                >
                  + 添加工作经历
                </el-button>
              </div>

              <!-- 添加经历表单 -->
              <el-form
                v-show="showExperienceForm"
                :model="experienceForm"
                label-width="100px"
                class="experience-form"
              >
                <el-form-item label="开始时间" required>
                  <el-date-picker
                    v-model="experienceForm.startTime"
                    type="month"
                    placeholder="选择开始时间"
                    format="YYYY-MM"
                    value-format="YYYY-MM"
                    style="width: 100%"
                  />
                </el-form-item>

                <el-form-item label="结束时间">
                  <el-date-picker
                    v-model="experienceForm.endTime"
                    type="month"
                    placeholder="选择结束时间"
                    format="YYYY-MM"
                    value-format="YYYY-MM"
                    style="width: 100%"
                  />
                  <el-checkbox v-model="experienceForm.isCurrent" style="margin-top: 8px">
                    至今
                  </el-checkbox>
                </el-form-item>

                <el-form-item label="经历描述" required>
                  <el-input
                    v-model="experienceForm.experienceContent"
                    type="textarea"
                    :rows="4"
                    placeholder="请描述您的工作内容、职位、主要成就等"
                  />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" @click="addExperience">添加</el-button>
                  <el-button @click="cancelAddExperience">取消</el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 提交按钮 -->
            <div class="form-actions">
              <el-button
                v-if="!editingApplicationId"
                type="primary"
                size="large"
                :loading="submitLoading"
                @click="handleSubmit"
                class="submit-btn"
              >
                {{ submitLoading ? '提交中...' : '提交申请' }}
              </el-button>
              <el-button
                v-else
                type="primary"
                size="large"
                :loading="submitLoading"
                @click="handleReSubmit"
                class="submit-btn"
              >
                {{ submitLoading ? '提交中...' : '重新提交' }}
              </el-button>
              <el-button @click="resetForm">重置表单</el-button>
            </div>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 申请记录 -->
      <el-tab-pane label="申请记录" name="records">
        <div class="records-section">
          <div v-if="loading" class="loading-state">
            <el-icon class="is-loading"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="applicationRecords.length === 0" class="empty-state">
            <el-empty description="暂无申请记录" />
            <el-button type="primary" @click="activeTab = 'apply'">去申请</el-button>
          </div>

          <div v-else class="records-list">
            <el-timeline>
              <el-timeline-item
                v-for="record in applicationRecords"
                :key="record.id"
                :timestamp="formatDate(record.createTime)"
                placement="top"
                :type="getStatusType(record.status)"
              >
                <el-card class="record-card">
                  <div class="record-header">
                    <h4>{{ record.lawyerName }} - 律师资格申请</h4>
                    <el-tag :type="getStatusType(record.status)" size="large">
                      {{ getStatusText(record.status) }}
                    </el-tag>
                  </div>

                  <div class="record-info">
                    <div class="info-row">
                      <span class="label">所属律所：</span>
                      <span class="value">{{ record.lawFirm }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">执业年限：</span>
                      <span class="value">{{ record.practiceYear }} 年</span>
                    </div>
                    <div class="info-row">
                      <span class="label">擅长领域：</span>
                      <span class="value">{{ record.expertise }}</span>
                    </div>
                  </div>

                  <div v-if="record.status === 2 && record.rejectReason" class="reject-reason">
                    <el-alert title="驳回原因" type="warning" :closable="false" show-icon>
                      {{ record.rejectReason }}
                    </el-alert>
                  </div>

                  <div v-if="record.status === 2" class="record-actions">
                    <el-button type="primary" size="small" @click="handleEditApplication(record)">
                      重新申请
                    </el-button>
                  </div>

                  <div v-if="record.status === 1" class="success-tip">
                    <el-alert
                      title="恭喜您已通过律师认证！"
                      type="success"
                      :closable="false"
                      show-icon
                    />
                    <div class="action-buttons">
                      <el-button type="success" size="large" @click="handleAccept()">
                        接受
                      </el-button>
                      <el-button type="warning" size="large" @click="handleCancel(record)">
                        取消
                      </el-button>
                    </div>
                  </div>

                  <div v-if="record.status === 0" class="pending-tip">
                    <el-alert title="申请待审核中..." type="warning" :closable="false" show-icon />
                    <div class="action-buttons">
                      <el-button type="warning" size="large" @click="handleCancel(record)">
                        取消申请
                      </el-button>
                    </div>
                  </div>

                  <div v-if="record.status === 3" class="accepted-tip">
                    <el-alert
                      title="您已接受律师资格，请等待系统处理"
                      type="success"
                      :closable="false"
                      show-icon
                    />
                  </div>

                  <div v-if="record.status === 4" class="cancelled-tip">
                    <el-alert title="申请已取消" type="info" :closable="false" show-icon />
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  submitApplication,
  getApplicationRecords,
  getApplicationDetail,
  editApplication,
  acceptLawyerQualification,
  cancelApplication,
} from '@/api/lawyer-application'
import { uploadAvatar } from '@/api/upload'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('apply')
const applyFormRef = ref(null)
const loading = ref(false)
const submitLoading = ref(false)
const showExperienceForm = ref(false)
const uploadLoading = ref(false)

// 申请表单数据
const applyForm = reactive({
  lawyerName: '',
  avatarUrl: '',
  lawyerIdCard: '',
  lawFirm: '',
  area: '',
  practiceYear: 0,
  expertise: '',
  introduction: '',
  contactInfo: '',
})

// 工作经历表单
const experienceForm = reactive({
  startTime: '',
  endTime: '',
  experienceContent: '',
  isCurrent: false,
})

// 工作经历列表
const experiences = ref([])

// 申请记录
const applicationRecords = ref([])

// 当前正在编辑的申请 ID
const editingApplicationId = ref(null)

// 表单验证规则
const applyRules = {
  lawyerName: [
    { required: true, message: '请输入律师姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' },
  ],
  lawyerIdCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    {
      pattern:
        /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/,
      message: '请输入正确的身份证号',
      trigger: 'blur',
    },
  ],
  lawFirm: [
    { required: true, message: '请输入所属律所', trigger: 'blur' },
    { min: 2, max: 100, message: '律所名称长度在 2 到 100 个字符', trigger: 'blur' },
  ],
  area: [{ required: true, message: '请输入所在地区', trigger: 'blur' }],
  practiceYear: [
    { required: true, message: '请输入执业年限', trigger: 'blur' },
    { type: 'number', min: 0, max: 50, message: '执业年限范围 0-50 年', trigger: 'blur' },
  ],
  expertise: [{ required: true, message: '请输入擅长领域', trigger: 'blur' }],
  contactInfo: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
}

// 计算擅长领域标签
const expertiseTags = computed(() => {
  if (!applyForm.expertise) return []
  return applyForm.expertise.split(/[,,]/).filter((tag) => tag.trim())
})

// 移除标签
const removeTag = (index) => {
  const tags = expertiseTags.value
  tags.splice(index, 1)
  applyForm.expertise = tags.join(',')
}

// 添加工作经历
const addExperience = () => {
  if (!experienceForm.startTime || !experienceForm.experienceContent) {
    ElMessage.warning('请填写开始时间和经历内容')
    return
  }

  if (experienceForm.isCurrent) {
    experienceForm.endTime = ''
  }

  experiences.value.push({
    startTime: experienceForm.startTime,
    endTime: experienceForm.endTime,
    experienceContent: experienceForm.experienceContent,
  })

  cancelAddExperience()
  ElMessage.success('添加成功')
}

// 取消添加经历
const cancelAddExperience = () => {
  showExperienceForm.value = false
  experienceForm.startTime = ''
  experienceForm.endTime = ''
  experienceForm.experienceContent = ''
  experienceForm.isCurrent = false
}

// 处理头像上传
const handleAvatarChange = async (file) => {
  try {
    uploadLoading.value = true

    // 验证文件类型和大小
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

    // 调用上传API
    const res = await uploadAvatar(file.raw)
    if (res.code === 200) {
      // 上传成功，设置头像URL
      applyForm.avatarUrl = res.data
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error('头像上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('网络异常，上传失败')
  } finally {
    uploadLoading.value = false
  }
}

// 删除工作经历
const removeExperience = (index) => {
  experiences.value.splice(index, 1)
  ElMessage.success('删除成功')
}

// 提交申请
const handleSubmit = async () => {
  if (!applyFormRef.value) return

  await applyFormRef.value.validate(async (valid) => {
    if (valid) {
      // 检查是否有至少一条工作经历（可选，但建议有）
      if (experiences.value.length === 0) {
        try {
          await ElMessageBox.confirm(
            '您还没有添加工作经历，这可能会影响审核通过率。确定要直接提交吗？',
            '提示',
            {
              confirmButtonText: '确定',
              cancelButtonText: '再想想',
              type: 'warning',
            },
          )
        } catch {
          return
        }
      }

      // 👇 新增：检查用户是否登录
      const userId = userStore.userInfo?.id
      if (!userId) {
        ElMessage.error('请先登录')
        setTimeout(() => {
          router.push('/login')
        }, 1000)
        return
      }
      submitLoading.value = true

      try {
        // 构造提交数据
        const submitData = {
          userId: userStore.userInfo.id,
          lawyerName: applyForm.lawyerName,
          avatarUrl: applyForm.avatarUrl,
          lawyerIdCard: applyForm.lawyerIdCard,
          lawFirm: applyForm.lawFirm,
          area: applyForm.area,
          practiceYear: applyForm.practiceYear,
          expertise: applyForm.expertise,
          introduction: applyForm.introduction,
          contactInfo: applyForm.contactInfo,
          experiences: experiences.value.map((exp) => ({
            startTime: exp.startTime,
            endTime: exp.endTime || null,
            experienceContent: exp.experienceContent,
          })),
        }

        console.log('提交申请数据:', submitData)

        // 调用后端接口提交申请
        const response = await submitApplication(submitData)

        if (response.code === 200) {
          ElMessage.success('申请提交成功，请耐心等待审核')
          resetForm()

          // 切换到申请记录标签页
          activeTab.value = 'records'
          await loadApplicationRecords()
        }
      } catch (error) {
        console.error('提交申请失败:', error)
        const errorMsg = error.response?.data?.msg || error.message || '提交失败，请稍后重试'
        ElMessage.error(errorMsg)
      } finally {
        submitLoading.value = false
      }
    } else {
      ElMessage.warning('请填写完整的申请信息')
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(applyForm, {
    lawyerName: '',
    avatarUrl: '',
    lawyerIdCard: '',
    lawFirm: '',
    area: '',
    practiceYear: 0,
    expertise: '',
    introduction: '',
    contactInfo: '',
  })
  experiences.value = []
  editingApplicationId.value = null
  applyFormRef.value?.clearValidate()
}

// 加载申请记录
const loadApplicationRecords = async () => {
  loading.value = true
  try {
    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.error('未获取到用户信息，请重新登录')
      setTimeout(() => {
        router.push('/login')
      }, 1000)
      return
    }

    const response = await getApplicationRecords(userId)

    if (response.code === 200 && response.data) {
      applicationRecords.value = response.data || []
    } else {
      applicationRecords.value = []
    }
  } catch (error) {
    console.error('加载申请记录失败:', error)
    ElMessage.error('加载申请记录失败')
    applicationRecords.value = []
  } finally {
    loading.value = false
  }
}

// 编辑申请（重新申请）
const handleEditApplication = async (record) => {
  try {
    // 获取申请详情
    const response = await getApplicationDetail(record.id)

    if (response.code === 200 && response.data) {
      const detail = response.data

      // 填充表单
      applyForm.lawyerName = detail.lawyerName
      applyForm.avatarUrl = detail.avatarUrl || ''
      applyForm.lawyerIdCard = detail.lawyerIdCard
      applyForm.lawFirm = detail.lawFirm
      applyForm.area = detail.area
      applyForm.practiceYear = detail.practiceYear
      applyForm.expertise = detail.expertise
      applyForm.introduction = detail.introduction || ''
      applyForm.contactInfo = detail.contactInfo

      // 填充工作经历
      experiences.value = (detail.experiences || []).map((exp) => ({
        startTime: exp.startTime,
        endTime: exp.endTime,
        experienceContent: exp.experienceContent,
      }))

      // 设置当前编辑的申请 ID
      editingApplicationId.value = record.id

      // 切换到申请标签页
      activeTab.value = 'apply'

      ElMessage.info('已加载申请信息，请修改完善后重新提交')
    }
  } catch (error) {
    console.error('获取申请详情失败:', error)
    ElMessage.error('获取申请详情失败')
  }
}

// 处理重新提交
const handleReSubmit = async () => {
  if (!applyFormRef.value) return

  await applyFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true

      try {
        const submitData = {
          id: editingApplicationId.value,
          userId: userStore.userInfo.id,
          lawyerName: applyForm.lawyerName,
          avatarUrl: applyForm.avatarUrl,
          lawyerIdCard: applyForm.lawyerIdCard,
          lawFirm: applyForm.lawFirm,
          area: applyForm.area,
          practiceYear: applyForm.practiceYear,
          expertise: applyForm.expertise,
          introduction: applyForm.introduction,
          contactInfo: applyForm.contactInfo,
          experiences: experiences.value.map((exp) => ({
            startTime: exp.startTime,
            endTime: exp.endTime || null,
            experienceContent: exp.experienceContent,
          })),
        }

        // 调用编辑接口
        const response = await editApplication(submitData)

        if (response.code === 200) {
          ElMessage.success('重新申请提交成功，请耐心等待审核')
          resetForm()

          // 切换到申请记录标签页
          activeTab.value = 'records'
          await loadApplicationRecords()
        }
      } catch (error) {
        console.error('重新申请失败:', error)
        const errorMsg = error.response?.data?.msg || error.message || '重新申请失败，请稍后重试'
        ElMessage.error(errorMsg)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 处理接受律师资格
const handleAccept = async () => {
  try {
    await ElMessageBox.confirm(
      '接受律师资格后，系统将把您的申请信息添加到律师档案，并退出登录。重新登录后即可成为执业律师。确定要接受吗？',
      '确认接受',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )

    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.error('用户信息异常，请重新登录')
      setTimeout(() => {
        router.push('/login')
      }, 1000)
      return
    }

    const response = await acceptLawyerQualification(userId)

    if (response.code === 200) {
      ElMessage.success(response.data || '律师资格已接受，请重新登录')

      // 清除用户信息并退出登录
      userStore.logout()

      // 跳转到登录页
      setTimeout(() => {
        router.push('/login')
      }, 1000)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('接受律师资格失败:', error)
      const errorMsg = error.response?.data?.msg || error.message || '接受失败，请稍后重试'
      ElMessage.error(errorMsg)
    }
  }
}

// 处理取消申请
const handleCancel = async (record) => {
  try {
    const statusText = record.status === 0 ? '待审核' : '已通过'
    await ElMessageBox.confirm(
      `确定要取消${statusText}的律师资格申请吗？取消后无法恢复。`,
      '确认取消',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )

    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.error('用户信息异常，请重新登录')
      setTimeout(() => {
        router.push('/login')
      }, 1000)
      return
    }

    const response = await cancelApplication(userId)

    if (response.code === 200) {
      ElMessage.success(response.data || '申请已取消')
      // 刷新申请记录列表
      await loadApplicationRecords()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消申请失败:', error)
      const errorMsg = error.response?.data?.msg || error.message || '取消失败，请稍后重试'
      ElMessage.error(errorMsg)
    }
  }
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'success',
    4: 'info',
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    0: '待审核',
    1: '已通过',
    2: '已驳回',
    3: '已接受',
    4: '已取消',
    5: '已注销',
  }
  return texts[status] || '未知'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.replace(/(\d{4}-\d{4}-\d{2})\s\d{2}:\d{2}:\d{2}/, '$1')
}

onMounted(() => {
  loadApplicationRecords()
})
</script>

<style scoped>
.be-lawyer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-title {
  font-size: 32px;
  color: #333;
  margin-bottom: 10px;
  font-weight: 600;
}

.page-subtitle {
  font-size: 16px;
  color: #666;
}

.lawyer-tabs {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.apply-section {
  padding: 20px;
}

.notice-alert {
  margin-bottom: 20px;
}

.notice-content {
  line-height: 1.8;
}

.notice-content ul {
  margin: 10px 0;
  padding-left: 20px;
}

.notice-content li {
  margin-bottom: 8px;
}

.form-section {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.section-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.section-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
}

.avatar-upload-section {
  width: 100%;
}

.avatar-uploader {
  width: 100%;
}

.avatar-upload-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-preview {
  width: 150px;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e0e0e0;
  margin-bottom: 10px;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 150px;
  height: 150px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-placeholder:hover {
  border-color: #409eff;
}

.avatar-icon {
  font-size: 32px;
  color: #909399;
  margin-bottom: 8px;
}

.avatar-placeholder span {
  font-size: 14px;
  color: #909399;
}

.expertise-tags {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  margin-right: 0;
}

.tips {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.experience-list {
  margin-bottom: 15px;
}

.experience-item {
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 10px;
}

.experience-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.experience-time {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.experience-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.add-experience-btn {
  width: 100%;
}

.experience-form {
  margin-top: 15px;
  padding: 20px;
  background: #fff;
  border: 1px solid #409eff;
  border-radius: 6px;
}

.form-actions {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.submit-btn {
  width: 200px;
  margin-right: 10px;
}

/* 申请记录样式 */
.records-section {
  padding: 20px;
}

.loading-state {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.loading-state .el-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.records-list {
  max-width: 800px;
  margin: 0 auto;
}

.record-card {
  margin-bottom: 20px;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.record-header h4 {
  margin: 0;
  color: #333;
  font-size: 16px;
}

.record-info {
  margin-top: 15px;
}

.info-row {
  display: flex;
  margin-bottom: 10px;
  font-size: 14px;
}

.info-row .label {
  width: 100px;
  color: #666;
  flex-shrink: 0;
}

.info-row .value {
  color: #333;
}

.reject-reason {
  margin-top: 15px;
}

.record-actions {
  margin-top: 15px;
  text-align: right;
}

.success-tip {
  margin-top: 15px;
}

.pending-tip {
  margin-top: 15px;
}

.accepted-tip {
  margin-top: 15px;
}

.cancelled-tip {
  margin-top: 15px;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 15px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .be-lawyer-container {
    padding: 10px;
  }

  .page-title {
    font-size: 24px;
  }

  .form-section {
    padding: 15px;
  }

  .section-title {
    font-size: 16px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-buttons .el-button {
    width: 100%;
  }
}
</style>
