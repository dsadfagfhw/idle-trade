<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listConversations } from '@/api/message'
import { onWsMessage } from '@/ws'
import type { WsEvent } from '@/ws'
import type { Conversation } from '@/types'

const router = useRouter()
const conversations = ref<Conversation[]>([])
let reloadTimer: number | undefined

async function load() {
  conversations.value = await listConversations()
}

function handleWs(event: WsEvent) {
  if (event.type !== 'MESSAGE') return
  // 防抖：新消息到达后刷新会话列表
  if (reloadTimer) return
  reloadTimer = window.setTimeout(() => {
    reloadTimer = undefined
    load()
  }, 300)
}

const unsubscribeWs = onWsMessage(handleWs)

onMounted(() => {
  load()
})

onBeforeUnmount(() => {
  unsubscribeWs()
  if (reloadTimer) clearTimeout(reloadTimer)
})
</script>

<template>
  <el-card class="chat-list">
    <h2>消息</h2>
    <div v-if="conversations.length === 0">
      <el-empty description="还没有消息，去商品详情页「联系卖家」吧" />
    </div>
    <div
      v-for="c in conversations"
      :key="c.userId + '-' + c.goodsId"
      class="conv"
      @click="router.push(`/chat/${c.userId}/${c.goodsId}`)"
    >
      <el-badge :value="c.unreadCount" :hidden="c.unreadCount === 0">
        <el-avatar :size="48" :src="c.avatar || undefined">{{ (c.nickname || '用户').slice(0, 1) }}</el-avatar>
      </el-badge>
      <div class="body">
        <div class="line1">
          <span class="name">{{ c.nickname || '用户' }}</span>
          <span class="goods">「{{ c.goodsTitle || '商品' }}」</span>
        </div>
        <div class="line2">{{ c.lastMessage }}</div>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.chat-list {
  max-width: 640px;
  margin: 0 auto;
}
.conv {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}
.conv:hover {
  background: #fafafa;
}
.body {
  flex: 1;
  overflow: hidden;
}
.line1 {
  display: flex;
  align-items: center;
  gap: 8px;
}
.name {
  font-weight: 600;
}
.goods {
  color: #999;
  font-size: 13px;
}
.line2 {
  margin-top: 4px;
  color: #666;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
