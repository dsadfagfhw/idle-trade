import { createRouter, createWebHistory } from 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: () => import('@/views/Home.vue') },
    { path: '/login', name: 'login', component: () => import('@/views/Login.vue') },
    { path: '/register', name: 'register', component: () => import('@/views/Register.vue') },
    { path: '/goods/:id', name: 'goods-detail', component: () => import('@/views/GoodsDetail.vue') },
    { path: '/user/:id', name: 'user-profile', component: () => import('@/views/UserProfile.vue') },
    { path: '/publish', name: 'publish', component: () => import('@/views/Publish.vue'), meta: { requiresAuth: true } },
    { path: '/my', name: 'my-goods', component: () => import('@/views/MyGoods.vue'), meta: { requiresAuth: true } },
    { path: '/favorites', name: 'my-favorites', component: () => import('@/views/MyFavorites.vue'), meta: { requiresAuth: true } },
    { path: '/orders', name: 'my-orders', component: () => import('@/views/OrderList.vue'), meta: { requiresAuth: true } },
    { path: '/chat', name: 'chat', component: () => import('@/views/ChatList.vue'), meta: { requiresAuth: true } },
    { path: '/chat/:userId/:goodsId', name: 'chat-window', component: () => import('@/views/ChatWindow.vue'), meta: { requiresAuth: true } },
  ],
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
