import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { title: '登录', requiresAuth: false }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: { title: '注册', requiresAuth: false }
    },
    {
      path: '/',
      component: () => import('@/views/Layout.vue'),
      redirect: '/schedule',
      children: [
        {
          path: 'schedule',
          name: 'Schedule',
          component: () => import('@/views/Schedule.vue'),
          meta: { title: '我的课表', icon: 'Calendar' }
        },
        {
          path: 'recommend',
          name: 'Recommend',
          component: () => import('@/views/Recommend.vue'),
          meta: { title: '智能推荐', icon: 'MagicStick' }
        },
        {
          path: 'map',
          name: 'Map',
          component: () => import('@/views/MapView.vue'),
          meta: { title: '校园地图', icon: 'Location' }
        },
        {
          path: 'stats',
          name: 'Stats',
          component: () => import('@/views/Stats.vue'),
          meta: { title: '学习统计', icon: 'DataAnalysis' }
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/Profile.vue'),
          meta: { title: '个人中心', icon: 'User' }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  document.title = `${to.meta.title || '智能课表'} - YOYO自习室`

  if (to.meta.requiresAuth === false) {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
