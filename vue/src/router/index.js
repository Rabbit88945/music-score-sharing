import {createRouter, createWebHistory} from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      // 管理员页面路由
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      redirect: '/manager/home',
      children: [
        { path: 'home', component: () => import('@/views/manager/Home.vue')},
        { path: 'admin', component: () => import('@/views/manager/Admin.vue')},
        { path: 'user', component: () => import('@/views/manager/User.vue')},
        { path: 'person', component: () => import('@/views/manager/Person.vue')},
        { path: 'password', component: () => import('@/views/manager/Password.vue')},
        { path: 'category', component: () => import('@/views/manager/Category.vue')},
        { path: 'goods', component: () => import('@/views/manager/Goods.vue')},
        { path: 'carousel', component: () => import('@/views/manager/Carousel.vue')},
        { path: 'notice', component: () => import('@/views/manager/Notice.vue')},
        { path: 'collect', component: () => import('@/views/manager/Collect.vue')},
        { path: 'comment', component: () => import('@/views/manager/Comment.vue')},
        { path: 'review', component: () => import('@/views/manager/Review.vue')},
        { path: 'complaint', component: () => import('@/views/manager/Complaint.vue')},
        { path: 'dataManager', component: () => import('@/views/manager/DataManager.vue')},
      ]
    },
    // 用户页面路由
    {
      path: '/front',
      component: () => import('@/views/front.vue'),
      redirect: '/front/home',
      children: [
        { path: 'home', component: () => import('@/views/front/Home.vue')},
        { path: 'person', component: () => import('@/views/front/Person.vue')},
        { path: 'password', component: () => import('@/views/front/Password.vue')},
        { path: 'goods', component: () => import('@/views/front/Goods.vue')},
        { path: 'goodsDetail', component: () => import('@/views/front/GoodsDetail.vue')},
        { path: 'userCollect', component: () => import('@/views/front/UserCollect.vue')},
        { path: 'mySheets', component: () => import('@/views/front/MySheets.vue')},
        { path: 'userComment', component: () => import('@/views/front/UserComment.vue')},
        { path: 'userComplaint', component: () => import('@/views/front/UserComplaint.vue')},
        { path: 'messageList', component: () => import('@/views/front/MessageList.vue')},
        { path: 'uploadSheet', component: () => import('@/views/front/UploadSheet.vue')},
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/register.vue') }
  ]
})

// 页面自动滑动到顶部
router.beforeEach(() => {
  window.scroll({top: 0, behavior: "smooth"})
})

export default router