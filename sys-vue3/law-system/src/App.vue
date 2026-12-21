<script setup>
import { RouterView, useRoute } from 'vue-router'
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
// import { useChatStore } from '@/stores/chat.js'

const route = useRoute()
const userStore = useUserStore()
const router = useRouter()
const userAvatar = computed(() => userStore.userInfo.avatar || '')
// const chatStore = useChatStore()
// 计算属性：是否已登录
const isLoggedIn = computed(() => userStore.isLoggedIn())
const userName = computed(() => userStore.userInfo.name || userStore.userInfo.account)

// 计算属性：是否是全屏页面（登录/注册页）
const isFullScreenPage = computed(() => route.meta.fullScreen)
// 计算属性：是否是律师
const isLawyerUser = computed(() => userStore.isLawyerUser())
// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(() => {
      userStore.logout()
      router.push('/login')
    })
    .catch(() => {
      // 用户取消
    })
}
// onMounted(() => {
//   // 如果用户已登录（刷新页面后 token 还在），自动连接 WS
//   if (sessionStorage.getItem('token') && userStore.userInfo) {
//     chatStore.initWebSocket()
//   }
// })
</script>

<template>
  <!-- 判断是否是全屏页面（如登录页） -->
  <template v-if="isFullScreenPage">
    <!-- 全屏页面：直接显示路由组件，不显示顶部导航 -->
    <RouterView />
  </template>
  <template v-else>
    <!-- 普通页面：显示顶部导航和内容 -->
    <div class="layout-container">
      <!-- 固定顶部：两行，始终不变 -->
      <div class="header-wrapper">
        <!-- 第一行：标题居中 -->
        <div class="title">法律智能咨询系统</div>

        <!-- 第二行：导航按钮（中间居中 + 右侧独立按钮） -->
        <div class="nav-tabs">
          <!-- 左侧居中组：保持原样 -->
          <div class="nav-center">
            <button
              class="nav-btn"
              :class="{ active: $route.path === '/' }"
              @click="$router.push('/')"
            >
              首页
            </button>
            <button
              class="nav-btn"
              :class="{ active: $route.path === '/applyHelp' }"
              @click="$router.push('/applyHelp')"
            >
              用户申请帮助
            </button>
            <button
              class="nav-btn"
              :class="{ active: $route.path === '/quiry' }"
              @click="$router.push('/quiry')"
            >
              寻找律师
            </button>
            <button
              class="nav-btn"
              :class="{ active: $route.path === '/connectLawyer' }"
              @click="$router.push('/connectLawyer')"
            >
              {{ isLawyerUser ? '联系客户' : '联系律师' }}
            </button>
            <button
              class="nav-btn"
              :class="{ active: $route.path === '/AILawyerHelper' }"
              @click="$router.push('/AILawyerHelper')"
            >
              律师助手
            </button>
            <button
              v-if="isLawyerUser"
              class="nav-btn"
              :class="{ active: $route.path.startsWith('/lawyer') }"
              @click="$router.push('/lawyer')"
            >
              律师工作台
            </button>
            <button
              v-if="!isLawyerUser"
              class="nav-btn"
              :class="{ active: $route.path === '/beLawyer' }"
              @click="$router.push('/beLawyer')"
            >
              成为律师
            </button>

            <button
              class="nav-btn"
              :class="{ active: $route.path === '/userInfo' }"
              @click="$router.push('/userInfo')"
            >
              个人信息
            </button>
          </div>

          <!-- 右侧区域：显示用户信息或登录按钮 -->
          <div class="nav-right">
            <template v-if="isLoggedIn">
              <!-- 已登录：显示用户名和退出按钮 -->
              <div class="user-info-box">
                <el-avatar
                  :src="userAvatar || ''"
                  :icon="userAvatar ? undefined : User"
                  size="32"
                  style="background: #409eff; margin-right: 8px"
                />
                <span class="user-name">{{ userName }}</span>
                <el-button
                  type="danger"
                  size="small"
                  @click="handleLogout"
                  style="margin-left: 12px"
                >
                  <el-icon><SwitchButton /></el-icon>
                  退出
                </el-button>
              </div>
            </template>
            <template v-else>
              <!-- 未登录：显示登录按钮 -->
              <el-button type="primary" size="small" @click="$router.push('/login')">
                <el-icon><User /></el-icon>
                登录/注册
              </el-button>
            </template>

            <!-- AI 帮助按钮 -->
            <button
              class="nav-btn right-btn"
              :class="{ active: $route.path === '/AiHelp' }"
              @click="$router.push('/AiHelp')"
            >
              AI 帮助
            </button>
          </div>
        </div>
      </div>

      <!-- 下方内容区域：路由展示区（始终在这里切换） -->
      <div class="content-box">
        <RouterView />
      </div>
    </div>
  </template>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 整体布局 */
.layout-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 固定顶部 */
/* ========== 核心：顶部固定定位，永不滚动 ========== */
.header-wrapper {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 999;
  background-color: #f8f9fa;
  padding: 15px 0;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}
/* 标题 */
.title {
  text-align: center;
  font-size: 26px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 12px;
}

/* 导航按钮最外层容器：实现【中间按钮居中 + 右侧按钮靠右】的布局 */
.nav-tabs {
  /* 使用 flex 布局，让子元素横向排列 */
  display: flex;
  /* 垂直方向居中对齐按钮 */
  align-items: center;
  /* 左右两端对齐：中间内容居中，右侧按钮贴右边 */
  justify-content: space-between;
  /* 左右内边距，防止右侧按钮贴紧屏幕边缘 */
  padding: 0 30px;
}

/* 中间按钮组容器：让原有按钮保持绝对居中，不受右侧按钮影响 */
.nav-center {
  /* 横向排列按钮 */
  display: flex;
  /* 按钮水平居中 */
  justify-content: center;
  /* 按钮之间的间距 */
  gap: 20px;
  /* 绝对定位，实现真正的屏幕居中 */
  position: absolute;
  /* 左边距离屏幕 50% */
  left: 50%;
  /* 向左偏移自身宽度的 50%，完成居中 */
  transform: translateX(-50%);
}

/* 右侧独立按钮区域 */
.nav-right {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

/* 用户信息框 */
.user-info-box {
  display: flex;
  align-items: center;
  padding: 6px 12px;
  background: #f0f2f5;
  border-radius: 20px;
  font-size: 14px;
  color: #333;
}

.user-name {
  font-weight: 500;
}

/* 导航按钮公共样式：所有按钮统一外观 */
.nav-btn {
  /* 按钮内边距，控制大小 */
  padding: 10px 24px;
  /* 字体大小 */
  font-size: 15px;
  /* 去掉默认边框 */
  border: none;
  /* 圆角，让按钮更好看 */
  border-radius: 25px;
  /* 按钮默认背景色 */
  background-color: #f8f9fa;
  /* 文字颜色 */
  color: #495057;
  /* 鼠标放上去变成小手 */
  cursor: pointer;
  /* hover 时过渡动画 */
  transition: all 0.3s ease;
  /* 阴影效果 */
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  /* 字体权重 */
  font-weight: 500;
}

/* 按钮 hover 状态 */
.nav-btn:hover {
  background-color: #e9ecef;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

/* 按钮激活（选中）状态样式 */
.nav-btn.active {
  /* 选中时的背景色（蓝色） */
  background-color: #409eff;
  /* 选中时文字变成白色 */
  color: white;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transform: translateY(-1px);
}

/* 右侧按钮特殊样式 */
.nav-btn.right-btn {
  background-color: #67c23a;
  color: white;
}

.nav-btn.right-btn:hover {
  background-color: #85ce61;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.nav-btn.right-btn.active {
  background-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

/* 内容区域：占满屏幕，单独滚动，避开顶部 */
.content-box {
  flex: 1;
  margin-top: 110px; /* 让出顶部高度 关键 */
  padding: 30px;
  font-size: 18px;
  background-color: #fff;
  overflow-y: auto; /* 只有内容区滚动 */
}
</style>
