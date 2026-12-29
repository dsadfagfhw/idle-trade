<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useChatStore } from '@/stores/chat'
import { connectWs, disconnectWs, onWsMessage } from '@/ws'
import type { WsEvent } from '@/ws'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const isLoggedIn = computed(() => !!userStore.token)
const nickname = computed(() => userStore.user?.nickname || userStore.user?.username || '用户')
const mobileMenuOpen = ref(false)

const navItems = computed(() => {
  const items = [{ label: '首页', path: '/' }]
  if (isLoggedIn.value) {
    items.push(
      { label: '发布', path: '/publish' },
      { label: '我的发布', path: '/my' },
      { label: '我的收藏', path: '/favorites' },
      { label: '我的订单', path: '/orders' },
      { label: '消息', path: '/chat' },
    )
  }
  return items
})

// WebSocket：收到新消息时刷新未读数；收到通知时弹窗提醒
const unsubscribeWs = onWsMessage((event: WsEvent) => {
  if (event.type === 'MESSAGE') {
    chatStore.refreshUnread()
  } else if (event.type === 'NOTIFY') {
    const n = event.data as { title?: string; content?: string }
    ElNotification({ title: n.title || '通知', message: n.content || '', type: 'info', duration: 5000 })
  }
})

watch(isLoggedIn, (loggedIn) => {
  if (loggedIn) {
    connectWs()
    chatStore.refreshUnread()
  } else {
    disconnectWs()
    chatStore.resetUnread()
  }
}, { immediate: true })

function go(path: string) {
  mobileMenuOpen.value = false
  router.push(path)
}

function logout() {
  userStore.logout()
  mobileMenuOpen.value = false
  router.push('/')
}

onMounted(() => {
  if (userStore.token) {
    userStore.fetchMe().catch(() => {})
  }
})

onBeforeUnmount(() => {
  unsubscribeWs()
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

      <div class="nav desktop-nav">
        <template v-for="item in navItems" :key="item.path">
          <el-badge
            v-if="item.path === '/chat'"
            :value="chatStore.unread"
            :hidden="chatStore.unread === 0"
          >
            <el-button text @click="router.push(item.path)">{{ item.label }}</el-button>
          </el-badge>
          <el-button v-else text @click="router.push(item.path)">{{ item.label }}</el-button>
        </template>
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
        <el-button class="hamburger" text @click="mobileMenuOpen = !mobileMenuOpen">☰</el-button>
      </div>
    </el-header>

    <transition name="slide">
      <div v-if="mobileMenuOpen" class="mobile-nav">
        <template v-for="item in navItems" :key="item.path">
          <el-badge
            v-if="item.path === '/chat'"
            :value="chatStore.unread"
            :hidden="chatStore.unread === 0"
          >
            <el-button text @click="go(item.path)">{{ item.label }}</el-button>
          </el-badge>
          <el-button v-else text @click="go(item.path)">{{ item.label }}</el-button>
        </template>
      </div>
    </transition>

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
.hamburger {
  display: none;
  font-size: 18px;
}
.mobile-nav {
  display: none;
  flex-direction: column;
  align-items: stretch;
  background: #fff;
  border-bottom: 1px solid #eef0f3;
  padding: 8px 16px;
  gap: 4px;
}
.mobile-nav .el-button {
  margin-left: 0;
  justify-content: flex-start;
  width: 100%;
}

/* 移动端 */
@media (max-width: 768px) {
  .desktop-nav {
    display: none;
  }
  .hamburger {
    display: inline-flex;
  }
  .mobile-nav {
    display: flex;
  }
  .logo-sub {
    display: none;
  }
  .header {
    padding: 0 12px;
  }
  .main {
    padding: 12px;
  }
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.2s ease;
}
.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>
