import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/dashboard/index.vue'), meta: { title: '首页' } },
      { path: 'system/user', name: 'SystemUser', component: () => import('../views/system/User.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', name: 'SystemRole', component: () => import('../views/system/Role.vue'), meta: { title: '角色管理' } },
      { path: 'system/menu', name: 'SystemMenu', component: () => import('../views/system/Menu.vue'), meta: { title: '菜单管理' } },
      { path: 'system/log', name: 'SystemLog', component: () => import('../views/system/Log.vue'), meta: { title: '操作日志' } },
      { path: 'player/list', name: 'PlayerList', component: () => import('../views/player/List.vue'), meta: { title: '球员列表' } },
      { path: 'coach/list', name: 'CoachList', component: () => import('../views/coach/List.vue'), meta: { title: '教练列表' } },
      { path: 'training/plan', name: 'TrainingPlan', component: () => import('../views/training/Plan.vue'), meta: { title: '训练计划' } },
      { path: 'training/registration', name: 'TrainingRegistration', component: () => import('../views/training/Registration.vue'), meta: { title: '训练报名' } },
      { path: 'training/book', name: 'TrainingBook', component: () => import('../views/training/Book.vue'), meta: { title: '训练预约' } },
      { path: 'course/list', name: 'CourseList', component: () => import('../views/course/List.vue'), meta: { title: '课程授课' } },
      { path: 'course/browse', name: 'CourseBrowse', component: () => import('../views/course/Browse.vue'), meta: { title: '课程浏览' } },
      { path: 'match/schedule', name: 'MatchSchedule', component: () => import('../views/match/Schedule.vue'), meta: { title: '赛事安排' } },
      { path: 'match/calendar', name: 'MatchCalendar', component: () => import('../views/match/Calendar.vue'), meta: { title: '赛事日程' } },
      { path: 'student/list', name: 'StudentList', component: () => import('../views/student/List.vue'), meta: { title: '学员信息' } },
      { path: 'announcement/list', name: 'AnnouncementList', component: () => import('../views/announcement/List.vue'), meta: { title: '公告管理' } },
      { path: 'announcement/browse', name: 'AnnouncementBrowse', component: () => import('../views/announcement/Browse.vue'), meta: { title: '公告浏览' } },
      { path: 'shop/category', name: 'ShopCategory', component: () => import('../views/shop/Category.vue'), meta: { title: '商品分类' } },
      { path: 'shop/goods', name: 'ShopGoods', component: () => import('../views/shop/Goods.vue'), meta: { title: '商品管理' } },
      { path: 'shop/browse', name: 'ShopBrowse', component: () => import('../views/shop/Browse.vue'), meta: { title: '商品购买' } },
      { path: 'shop/order', name: 'ShopOrder', component: () => import('../views/shop/Order.vue'), meta: { title: '订单管理' } },
      { path: 'member/list', name: 'MemberList', component: () => import('../views/member/List.vue'), meta: { title: '会员列表' } },
      { path: 'member/recharge', name: 'MemberRecharge', component: () => import('../views/member/Recharge.vue'), meta: { title: '充值记录' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } },
    ]
  },
  {
    path: '/u',
    name: 'UserLayout',
    component: () => import('../views/UserLayout.vue'),
    redirect: '/u/dashboard',
    children: [
      { path: 'dashboard', name: 'UserDashboard', component: () => import('../views/dashboard/UserDashboard.vue'), meta: { title: '首页' } },
      { path: 'training', name: 'UserTraining', component: () => import('../views/training/Book.vue'), meta: { title: '训练预约' } },
      { path: 'courses', name: 'UserCourses', component: () => import('../views/course/Browse.vue'), meta: { title: '课程选修' } },
      { path: 'matches', name: 'UserMatches', component: () => import('../views/match/Calendar.vue'), meta: { title: '赛事日程' } },
      { path: 'announcements', name: 'UserAnnouncements', component: () => import('../views/announcement/Browse.vue'), meta: { title: '公告' } },
      { path: 'shop', name: 'UserShop', component: () => import('../views/shop/Browse.vue'), meta: { title: '俱乐部商城' } },
      { path: 'orders', name: 'UserOrders', component: () => import('../views/shop/Order.vue'), meta: { title: '我的订单' } },
      { path: 'membership', name: 'UserMembership', component: () => import('../views/member/Recharge.vue'), meta: { title: '会员中心' } },
      { path: 'my-activity', name: 'UserMyActivity', component: () => import('../views/MyActivity.vue'), meta: { title: '我的报名' } },
      { path: 'profile', name: 'UserProfile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (to.path !== '/login' && to.path !== '/register' && !userInfoStr) {
    next('/login')
    return
  }

  if (userInfoStr) {
    const userInfo = JSON.parse(userInfoStr)
    if (userInfo.roleId === 3) {
      if (to.path.startsWith('/u') || to.path === '/login' || to.path === '/register') {
        next()
      } else if (to.path === '/dashboard' || to.path === '/') {
        next('/u/dashboard')
      } else {
        next('/u/dashboard')
      }
      return
    }

    if (userInfo.roleId !== 3 && to.path.startsWith('/u')) {
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
