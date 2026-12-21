<template>
  <div class="login-container">
    <!-- 左侧装饰区域 -->
    <div class="login-banner">
      <div class="banner-content">
        <h1 class="banner-title">法律咨询系统</h1>
        <p class="banner-subtitle">专业法律服务，就在您身边</p>
        <div class="banner-features">
          <div class="feature-item">
            <el-icon class="feature-icon"><Document /></el-icon>
            <span>专业律师团队</span>
          </div>
          <div class="feature-item">
            <el-icon class="feature-icon"><UserFilled /></el-icon>
            <span>一对一咨询</span>
          </div>
          <div class="feature-item">
            <el-icon class="feature-icon"><Service /></el-icon>
            <span>7×24 小时在线</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-wrapper">
      <div class="login-box">
        <div class="login-header">
          <h2 class="login-title">欢迎登录</h2>
          <p class="login-subtitle">请输入您的账号和密码</p>
        </div>
        <el-alert
          v-if="route.query.needLogin"
          type="info"
          :closable="false"
          show-icon
          style="margin-top: 16px"
        >
          若要访问此功能，请尽快登录吧
        </el-alert>

        <!-- 登录表单 -->
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          size="large"
        >
          <el-form-item prop="account">
            <el-input
              v-model="loginForm.account"
              placeholder="请输入账号"
              clearable
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              show-password
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
              <el-link type="primary" :underline="false" @click="showForgotPassword">
                忘记密码？
              </el-link>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loginLoading"
              @click="handleLogin"
              style="width: 100%"
            >
              {{ loginLoading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>

          <el-form-item>
            <el-button type="default" size="large" @click="handleTrial" style="width: 100%">
              试 用
            </el-button>
          </el-form-item>

          <div class="divider">
            <span>其他登录方式</span>
          </div>

          <div class="social-login">
            <el-button circle class="social-btn">
              <el-icon><ChatDotRound /></el-icon>
            </el-button>
            <el-button circle class="social-btn">
              <el-icon><Platform /></el-icon>
            </el-button>
          </div>

          <div class="login-footer">
            还没有账号？
            <el-link type="primary" :underline="false" @click="showRegister"> 立即注册 </el-link>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 注册弹窗 -->
    <el-dialog
      v-model="registerDialogVisible"
      title="用户注册"
      width="500px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        size="large"
      >
        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="请输入手机号"
            maxlength="11"
            clearable
          >
            <template #prefix>
              <el-icon><Phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="验证码" prop="code">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-input
              v-model="registerForm.code"
              placeholder="请输入验证码"
              maxlength="6"
              clearable
              style="flex: 1"
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
            <el-button :disabled="countdown > 0" @click="sendCode">
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </el-button>
          </div>
          <!-- 显示后端返回的验证码 -->
          <div v-if="smsCode" class="sms-code-display">
            <el-alert title="测试验证码" type="info" :closable="false" show-icon>
              <strong>验证码：{{ smsCode }}</strong>
            </el-alert>
          </div>
        </el-form-item>

        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请设置用户名" clearable>
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请设置密码（6-20 位）"
            show-password
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <!--
        <el-form-item label="用户类型" prop="userType">
          <el-radio-group v-model="registerForm.userType">
            <el-radio value="user">普通用户</el-radio>
            <el-radio value="lawyer">律师</el-radio>
          </el-radio-group>
        </el-form-item> -->
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="registerDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="registerLoading" @click="handleRegister">
            {{ registerLoading ? '注册中...' : '确定' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { sendSmsCode } from '@/api/user/user'
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 表单引用，
const loginFormRef = ref(null)
const registerFormRef = ref(null)

// 登录状态
const loginLoading = ref(false)

// 注册弹窗
const registerDialogVisible = ref(false)
const registerLoading = ref(false)
const countdown = ref(0) //// 验证码倒计时
const smsCode = ref('') // 存储后端返回的验证码
// 登录表单数据
const loginForm = reactive({
  account: '',
  password: '',
  remember: false,
})

// 登录表单验证规则
const loginRules = {
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度在 3 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
  ],
}

// 注册表单数据
const registerForm = reactive({
  phone: '',
  code: '',
  username: '',
  password: '',
  confirmPassword: '',
  // userType: 'user',
})

// 注册表单验证规则
const registerRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为 6 位数字', trigger: 'blur' },
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
  // userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
}

// 处理登录
const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loginLoading.value = true

      try {
        // 调用登录接口，// 调用的是userStore的方法
        const result = await userStore.login(loginForm.account, loginForm.password)

        if (result.success) {
          ElMessage.success('登录成功')

          // 判断是否有 redirect 参数
          const redirect = route.query.redirect || '/'

          // 登录后跳转到原页面或首页
          setTimeout(() => {
            router.push(redirect)
          }, 500)
        } else {
          ElMessage.error(result.msg || '登录失败')
        }
      } catch (error) {
        console.error('登录失败:', error)
        ElMessage.error(error.message || '登录失败，请检查账号密码')
      } finally {
        loginLoading.value = false
      }
    } else {
      ElMessage.warning('请填写完整的登录信息')
    }
  })
}

// 显示注册弹窗
const showRegister = () => {
  registerDialogVisible.value = true
  // 重置表单
  Object.assign(registerForm, {
    phone: '',
    code: '',
    username: '',
    password: '',
    confirmPassword: '',
    // userType: 'user',
  })
}

// 发送验证码
// 发送验证码
const sendCode = async () => {
  if (!registerForm.phone || !/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }

  try {
    const result = await sendSmsCode({ phone: registerForm.phone })

    if (result.code === 200 && result.data) {
      // 显示后端返回的验证码
      smsCode.value = result.data.code || ''
      ElMessage.success('验证码已发送')

      // 开始倒计时
      countdown.value = 60
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
    } else {
      ElMessage.error(result.msg || '发送失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error(error.message || '发送验证码失败')
  }
}

// 处理注册
// 处理注册
const handleRegister = async () => {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registerLoading.value = true

      try {
        // 调用注册接口
        const registerData = {
          phone: registerForm.phone,
          code: registerForm.code,
          name: registerForm.username,
          password: registerForm.password,
        }

        const result = await userStore.register(registerData)

        if (result.success) {
          ElMessage.success('注册并登录成功')
          registerDialogVisible.value = false

          // 注册成功后直接跳转到首页或原页面
          const redirect = route.query.redirect || '/'
          setTimeout(() => {
            router.push(redirect)
          }, 500)
        } else {
          ElMessage.error(result.msg || '注册失败')
        }
      } catch (error) {
        console.error('注册失败:', error)
        ElMessage.error(error.message || '注册失败，请稍后重试')
      } finally {
        registerLoading.value = false
      }
    } else {
      ElMessage.warning('请填写完整的注册信息')
    }
  })
}
// 忘记密码
const showForgotPassword = () => {
  ElMessageBox.alert('请联系客服重置密码：400-123-4567', '忘记密码', {
    confirmButtonText: '知道了',
    type: 'info',
  })
}

// 处理试用
const handleTrial = () => {
  router.push('/')
}
</script>

<style scoped>
.login-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 左侧装饰区域 */
.login-banner {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #fff;
}

.banner-content {
  max-width: 500px;
}

.banner-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 16px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.banner-subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.banner-features {
  display: grid;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  background: rgba(255, 255, 255, 0.1);
  padding: 16px 20px;
  border-radius: 8px;
  backdrop-filter: blur(10px);
}

.feature-icon {
  font-size: 28px;
  color: #ffd700;
}

/* 右侧登录表单 */
.login-form-wrapper {
  width: 500px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
}

.login-box {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-title {
  font-size: 32px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 600;
}

.login-subtitle {
  font-size: 14px;
  color: #999;
}

.login-form {
  width: 100%;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.divider {
  position: relative;
  text-align: center;
  margin: 24px 0;
}

.divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: #e4e7ed;
}

.divider span {
  position: relative;
  background: #fff;
  padding: 0 16px;
  color: #999;
  font-size: 14px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;
}

.social-btn {
  width: 48px;
  height: 48px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.social-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.login-footer {
  text-align: center;
  font-size: 14px;
  color: #666;
}

/* 注册表单 */
.register-form {
  padding: 20px 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 验证码显示样式 */
.sms-code-display {
  margin-top: 8px;
  width: 100%;
}

.sms-code-display :deep(.el-alert) {
  padding: 8px 12px;
  background-color: #f4f4f5;
  border-radius: 4px;
}

.sms-code-display strong {
  font-size: 16px;
  color: #409eff;
  letter-spacing: 2px;
}
/* 响应式适配 */
@media (max-width: 968px) {
  .login-banner {
    display: none;
  }

  .login-form-wrapper {
    width: 100%;
    padding: 20px;
  }

  .banner-title {
    font-size: 32px;
  }

  .banner-subtitle {
    font-size: 16px;
  }
}
</style>
