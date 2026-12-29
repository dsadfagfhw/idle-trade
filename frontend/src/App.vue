<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const isLoggedIn = computed(() => !!userStore.token)
const nickname = computed(() => userStore.user?.nickname || userStore.user?.username || '用户')

function logout() {
  userStore.logout()
  router.push('/')
}

onMounted(() => {
  if (userStore.token) {
    userStore.fetchMe().catch(() => {})
  }
})
</script>

<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="logo" @click="router.push('/')">
        <span class="logo-icon">🛍️</span>
        <span class="logo-text">估闲</span>
        <span class="logo-sub">AI 闲置交易</span>
      </div>
      <div class="nav">
        <el-button text @click="router.push('/')">首页</el-button>
        <el-button v-if="isLoggedIn" text @click="router.push('/publish')">发布</el-button>
        <el-button v-if="isLoggedIn" text @click="router.push('/my')">我的发布</el-button>
        <el-button v-if="isLoggedIn" text @click="router.push('/favorites')">我的收藏</el-button>
        <el-button v-if="isLoggedIn" text @click="router.push('/orders')">我的订单</el-button>
        <el-button v-if="isLoggedIn" text @click="router.push('/chat')">消息</el-button>
      </div>
      <div class="user">
        <template v-if="isLoggedIn">
          <el-dropdown>
            <span class="nickname">{{ nickname }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text @click="router.push('/login')">登录</el-button>
          <el-button type="primary" @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #eef0f3;
  background: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}
.logo {
  display: flex;
  align-items: baseline;
  gap: 6px;
  cursor: pointer;
}
.logo-icon {
  font-size: 22px;
}
.logo-text {
  font-weight: 800;
  font-size: 20px;
  color: #ff6b35;
}
.logo-sub {
  font-size: 12px;
  color: #9aa0a8;
}
.nav {
  display: flex;
  gap: 8px;
}
.nickname {
  cursor: pointer;
  color: #409eff;
}
.main {
  background: #f5f7fa;
}
</style>
