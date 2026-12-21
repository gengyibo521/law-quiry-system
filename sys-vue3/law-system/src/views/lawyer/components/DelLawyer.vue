<template>
  <div class="del-lawyer-container">
    <el-card class="del-lawyer-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><WarningFilled /></el-icon>
          <span class="header-title">注销律师身份</span>
        </div>
      </template>

      <!-- 律师信息展示 -->
      <div class="lawyer-info-section" v-loading="loading">
        <div class="info-title">
          <el-icon><User /></el-icon>
          <span>当前律师信息</span>
        </div>

        <div class="lawyer-profile" v-if="lawyerInfo">
          <div class="profile-avatar">
            <el-avatar :src="lawyerInfo.avatarUrl" :icon="User" size="80" />
          </div>
          <div class="profile-details">
            <div class="detail-row">
              <span class="label">姓名：</span>
              <span class="value">{{ lawyerInfo.lawyerName }}</span>
            </div>
            <div class="detail-row">
              <span class="label">执业机构：</span>
              <span class="value">{{ lawyerInfo.lawFirm }}</span>
            </div>
            <div class="detail-row">
              <span class="label">执业地区：</span>
              <span class="value">{{ lawyerInfo.area }}</span>
            </div>
            <div class="detail-row">
              <span class="label">执业年限：</span>
              <span class="value">{{ lawyerInfo.practiceYear }}年</span>
            </div>
            <div class="detail-row">
              <span class="label">擅长领域：</span>
              <div class="expertise-tags">
                <el-tag
                  v-for="tag in lawyerInfo.expertise"
                  :key="tag"
                  size="small"
                  style="margin-right: 6px; margin-bottom: 4px"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
            <div class="detail-row">
              <span class="label">执业证号：</span>
              <span class="value">{{ lawyerInfo.licenseNumber || '暂无' }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 警告提示区域 -->
      <div class="warning-section">
        <el-alert title="重要提示" type="warning" :closable="false" show-icon class="mb-20">
          <template #default>
            <div class="alert-content">
              <p class="alert-title">⚠️ 注销之后，将退回普通用户</p>
              <ul class="alert-list">
                <li>注销后，您的律师身份将被取消，恢复为普通用户身份</li>
                <li>您的所有律师相关信息（执业信息、经验案例等）将被隐藏</li>
                <li>已建立的用户咨询关系可能会受到影响</li>
                <li>注销操作不可逆，如需重新成为律师，需重新提交申请</li>
                <li>请谨慎考虑后再进行此操作</li>
              </ul>
            </div>
          </template>
        </el-alert>

        <el-alert title="确认须知" type="error" :closable="false" show-icon>
          <template #default>
            <div class="alert-content">
              <p class="alert-title">❗ 操作确认</p>
              <ul class="alert-list">
                <li>点击"确认注销"后，系统将开始 15 秒倒计时</li>
                <li>倒计时结束后，方可确认注销操作</li>
                <li>注销成功后，您将自动退出登录</li>
                <li>再次登录时，将以普通用户身份进入系统</li>
              </ul>
            </div>
          </template>
        </el-alert>
      </div>

      <!-- 操作按钮区域 -->
      <div class="action-section">
        <el-checkbox v-model="hasReadAndAgree" class="agree-checkbox">
          我已阅读并理解上述提示，自愿承担注销后果
        </el-checkbox>

        <div class="button-group">
          <el-button @click="handleCancel" :disabled="isConfirming"> 取消 </el-button>

          <el-button
            type="danger"
            @click="startConfirmation"
            :disabled="!hasReadAndAgree || isConfirmed || isConfirming"
            :loading="submitting"
          >
            {{ buttonText }}
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 二次确认弹窗 -->
    <el-dialog
      v-model="confirmDialogVisible"
      title="最终确认"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div class="confirm-dialog-content">
        <el-icon class="dialog-icon" color="#F56C6C"><CircleCloseFilled /></el-icon>
        <p class="dialog-text">您确定要注销律师身份吗？</p>
        <p class="dialog-subtext">此操作不可恢复，请三思而后行！</p>

        <div class="countdown-display" v-if="countdown > 0">
          <el-progress
            type="circle"
            :percentage="((15 - countdown) / 15) * 100"
            :stroke-width="8"
            :format="() => `${countdown}s`"
            :width="120"
            :status="countdown <= 5 ? 'exception' : ''"
          />
          <p class="countdown-text">请等待 {{ countdown }} 秒后可确认</p>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeConfirmDialog" :disabled="countdown > 0"> 返回 </el-button>
          <el-button
            type="danger"
            @click="confirmCancel"
            :disabled="countdown > 0"
            :loading="submitting"
          >
            确认注销
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, toRefs, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getLawyerDetail, cancelLawyerIdentity } from '@/api/lawyer'

const router = useRouter()
const userStore = useUserStore()

// 状态管理
const state = reactive({
  loading: false,
  submitting: false,
  hasReadAndAgree: false,
  isConfirmed: false,
  isConfirming: false,
  confirmDialogVisible: false,
  countdown: 0,
  countdownTimer: null,
  lawyerInfo: null,
})

const {
  loading,
  submitting,
  hasReadAndAgree,
  isConfirmed,
  isConfirming,
  confirmDialogVisible,
  countdown,
  lawyerInfo,
} = toRefs(state)

// 计算按钮文本
const buttonText = computed(() => {
  if (state.isConfirmed) return '已确认注销'
  if (state.isConfirming) return `请等待 ${state.countdown} 秒`
  return '确认注销'
})

// 获取律师信息
const fetchLawyerInfo = async () => {
  state.loading = true
  try {
    const lawyerId = userStore.lawyerId
    if (!lawyerId) {
      ElMessage.error('未找到律师 ID')
      return
    }

    const res = await getLawyerDetail(lawyerId)
    if (res.code === 200 && res.data) {
      state.lawyerInfo = res.data
    } else {
      ElMessage.error('获取律师信息失败')
    }
  } catch (error) {
    console.error('获取律师信息失败:', error)
    ElMessage.error('加载律师信息失败')
  } finally {
    state.loading = false
  }
}

// 开始确认流程
const startConfirmation = () => {
  if (!state.hasReadAndAgree) {
    ElMessage.warning('请先勾选同意协议')
    return
  }

  state.confirmDialogVisible = true
  state.isConfirming = true
  state.countdown = 15

  // 启动倒计时
  state.countdownTimer = setInterval(() => {
    state.countdown--

    if (state.countdown <= 0) {
      clearInterval(state.countdownTimer)
      state.isConfirming = false
      ElMessage.success('现在可以确认注销了')
    }
  }, 1000)
}

// 关闭确认弹窗
const closeConfirmDialog = () => {
  if (state.countdownTimer) {
    clearInterval(state.countdownTimer)
  }
  state.confirmDialogVisible = false
  state.isConfirming = false
  state.countdown = 0
}

// 确认注销
const confirmCancel = async () => {
  if (state.countdown > 0) {
    ElMessage.warning('请等待倒计时结束')
    return
  }

  try {
    state.submitting = true

    // 调用注销接口
    const userId = userStore.userInfo.id
    const lawyerId = userStore.lawyerId

    await cancelLawyerIdentity({
      userId,
      lawyerId,
      reason: '用户主动注销',
    })

    ElMessage.success('注销成功')
    state.isConfirmed = true

    // 关闭弹窗
    closeConfirmDialog()

    // 延迟退出登录
    setTimeout(async () => {
      // 清除本地存储
      userStore.logout()

      ElMessage.success('已退出登录，请重新登录')

      // 跳转到登录页
      router.push('/login')
    }, 1500)
  } catch (error) {
    console.error('注销失败:', error)
    ElMessage.error(error.message || '注销失败，请稍后重试')
  } finally {
    state.submitting = false
  }
}

// 取消操作
const handleCancel = () => {
  if (state.isConfirming) {
    ElMessageBox.confirm('倒计时正在进行中，确定要取消吗？', '提示', {
      confirmButtonText: '确定取消',
      cancelButtonText: '继续',
      type: 'warning',
    })
      .then(() => {
        closeConfirmDialog()
        ElMessage.info('已取消操作')
      })
      .catch(() => {
        // 继续操作
      })
  } else {
    ElMessageBox.confirm('确定要取消注销操作吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '再想想',
      type: 'info',
    })
      .then(() => {
        ElMessage.info('已取消')
        router.push('/lawyer')
      })
      .catch(() => {
        // 继续操作
      })
  }
}

// 生命周期
onMounted(() => {
  fetchLawyerInfo()
})
</script>

<style scoped>
.del-lawyer-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.del-lawyer-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  font-size: 24px;
  color: #e6a23c;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

/* 律师信息区域 */
.lawyer-info-section {
  margin-bottom: 24px;
}

.info-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f0f0;
}

.lawyer-profile {
  display: flex;
  gap: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 8px;
}

.profile-avatar {
  flex-shrink: 0;
}

.profile-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  font-size: 14px;
  line-height: 1.6;
}

.label {
  color: #666;
  font-weight: 500;
  min-width: 80px;
  flex-shrink: 0;
}

.value {
  color: #333;
  font-weight: 500;
}

.expertise-tags {
  display: flex;
  flex-wrap: wrap;
}

/* 警告区域 */
.warning-section {
  margin-bottom: 24px;
}

.alert-content {
  padding: 4px 0;
}

.alert-title {
  font-weight: 600;
  margin-bottom: 12px;
  font-size: 15px;
}

.alert-list {
  margin: 0;
  padding-left: 20px;
}

.alert-list li {
  margin-bottom: 8px;
  line-height: 1.6;
  color: #666;
  font-size: 14px;
}

.mb-20 {
  margin-bottom: 20px;
}

/* 操作区域 */
.action-section {
  border-top: 1px solid #e4e7ed;
  padding-top: 20px;
}

.agree-checkbox {
  margin-bottom: 20px;
  display: block;
  font-size: 14px;
  color: #666;
}

.button-group {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 确认弹窗 */
.confirm-dialog-content {
  text-align: center;
  padding: 20px 0;
}

.dialog-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.dialog-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 16px 0 8px;
}

.dialog-subtext {
  font-size: 14px;
  color: #999;
  margin: 8px 0;
}

.countdown-display {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 24px;
}

.countdown-text {
  margin-top: 16px;
  font-size: 14px;
  color: #666;
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
}

/* 响应式 */
@media (max-width: 768px) {
  .lawyer-profile {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .detail-row {
    justify-content: center;
  }

  .expertise-tags {
    justify-content: center;
  }

  .button-group {
    flex-direction: column-reverse;
  }

  .button-group .el-button {
    width: 100%;
  }
}
</style>
