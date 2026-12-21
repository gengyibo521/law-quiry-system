import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginVue.vue'),
      meta: { requiresAuth: false, fullScreen: true }, // 登录页面不需要验证
    },
    {
      path: '/lawyer',
      name: 'lawyer',
      component: () => import('@/views/lawyer/LawyerWorkspace.vue'),
      children: [
        // 默认 /lawyer 显示主页
        {
          path: '',
          name: 'lawyer-home',
          component: () => import('@/views/lawyer/components/HomeInfo.vue'),
        },
        // /lawyer/edit 显示修改信息
        {
          path: 'edit', // 👈 这里不要写 /edit，要写 edit
          name: 'lawyer-edit',
          component: () => import('@/views/lawyer/components/EditInfo.vue'),
        },
        // /lawyer/experience
        {
          path: 'experience',
          name: 'lawyer-experience',
          component: () => import('@/views/lawyer/components/ExperiencePage.vue'),
        },
        // /lawyer/chat
        {
          path: 'chat',
          name: 'lawyer-chat',
          component: () => import('@/views/lawyer/components/ChatView.vue'), // 你自己建页面
        },
        //
        {
          path: 'DelLawyer',
          name: 'DelLawyer',
          component: () => import('@/views/lawyer/components/DelLawyer.vue'),
        },
      ],
    },
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/IndexView.vue'),
    },
    {
      path: '/quiry',
      name: 'quiry',
      component: () => import('@/views/InquiryView.vue'),
    },
    {
      path: '/beLawyer',
      name: 'beLawyer',
      component: () => import('@/views/BeLawyer.vue'),
    },
    {
      path: '/connectLawyer',
      name: 'connectLawyer',
      component: () => import('@/views/ConnectLawyer.vue'),
    },
    {
      path: '/AiHelp',
      name: 'AiHelp',
      component: () => import('@/views/AiHelp.vue'),
    },
    {
      path: '/userInfo',
      name: 'userInfo',
      component: () => import('@/views/UserInfo.vue'),
    },
    {
      path: '/applyHelp',
      name: 'applyHelp',
      component: () => import('@/views/ApplyHelp.vue'),
    },
    {
      path: '/AILawyerHelper',
      name: 'AILawyerHelper',
      component: () => import('@/views/AILawyerHelper.vue'),
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

// 路由守卫：判断是否需要登录
router.beforeEach((to, from, next) => {
  const token = sessionStorage.getItem('token')
  const isLawyer = sessionStorage.getItem('isLawyer')
  // // 不需要登录的页面列表
  const publicPages = ['/login', '/', '/quiry', '/AiHelp']

  // 如果访问的是登录页面，直接放行
  if (to.path === '/login') {
    // 如果已经登录，跳转到首页
    if (token) {
      next('/')
    } else {
      next()
    }
    return
  }
  // 检查是否是律师工作台相关路由
  if (to.path.startsWith('/lawyer')) {
    // 没有登录
    if (!token) {
      next({
        path: '/login',
        query: { redirect: to.fullPath },
      })
      return
    }

    // 已登录但不是律师
    if (isLawyer !== '1') {
      // 显示没有权限提示
      next({
        path: '/',
        query: { noauth: '1' }, // 提示没有权限
      })
      return
    }

    // 是律师，允许访问
    next()
    return
  }
  // 检查是否是公共页面
  if (publicPages.includes(to.path)) {
    next()
    return
  }
  // 其他页面都需要登录
  if (token) {
    next()
  } else {
    // 没有登录，重定向到登录页面，并记录原始目标路径
    next({
      path: '/login',
      // query: { redirect: to.fullPath },
      query: { redirect: to.fullPath, needLogin: '1' },
    })
  }
})

export default router
