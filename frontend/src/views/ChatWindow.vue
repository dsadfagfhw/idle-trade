<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGoods } from '@/api/goods'
import { listMessages, markRead, sendMessage } from '@/api/message'
import { getUserProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { Goods, Message, UserProfile } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const other = ref<UserProfile | null>(null)
const goods = ref<Goods | null>(null)
const messages = ref<Message[]>([])
const input = ref('')
const listEl = ref<HTMLElement>()
let timer: number | undefined

const otherId = Number(route.params.userId)
const goodsId = Number(route.params.goodsId)

async function loadMessages() {
  messages.value = await listMessages(otherId, goodsId)
  await nextTick()
  listEl.value?.scrollTo({ top: listEl.value.scrollHeight })
}

async function send() {
  const content = input.value.trim()
  if (!content) return
  await sendMessage({ receiverId: otherId, goodsId, content })
  input.value = ''
  await loadMessages()
}

const isMine = (m: Message) => m.senderId === userStore.user?.id

onMounted(async () => {
  other.value = await getUserProfile(otherId)
  goods.value = await getGoods(goodsId)
  await loadMessages()
  await markRead(otherId, goodsId)
  timer = window.setInterval(loadMessages, 2000)
})
onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})

function back() {
  router.push('/chat')
}
</script>

<template>
  <div class="chat-window">
    <div class="head">
      <el-button text @click="back">← 返回</el-button>
      <div class="head-info">
        <span class="name">{{ other?.nickname || '用户' }}</span>
        <span class="goods" @click="router.push(`/goods/${goodsId}`)">「{{ goods?.title }}」¥{{ goods?.price }}</span>
      </div>
    </div>

    <div ref="listEl" class="messages">
      <div v-for="m in messages" :key="m.id" :class="['msg', isMine(m) ? 'mine' : 'theirs']">
        <div class="bubble">{{ m.content }}</div>
      </div>
      <div v-if="messages.length === 0" class="empty">打个招呼吧~</div>
    </div>

    <div class="input-area">
      <el-input
        v-model="input"
        placeholder="输入消息，回车发送"
        @keyup.enter="send"
        maxlength="2000"
      />
      <el-button type="primary" @click="send">发送</el-button>
    </div>
  </div>
</template>

<style scoped>
.chat-window {
  max-width: 640px;
  margin: 0 auto;
  height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
}
.head {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fff;
  border-bottom: 1px solid #eee;
}
.head-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.name {
  font-weight: 600;
}
.goods {
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
}
.messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f5f7fa;
}
.msg {
  display: flex;
  margin-bottom: 12px;
}
.msg.mine {
  justify-content: flex-end;
}
.msg.theirs {
  justify-content: flex-start;
}
.bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 8px;
  background: #fff;
  line-height: 1.5;
  word-break: break-word;
}
.mine .bubble {
  background: #409eff;
  color: #fff;
}
.empty {
  text-align: center;
  color: #aaa;
  margin-top: 40px;
}
.input-area {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #fff;
  border-top: 1px solid #eee;
}
</style>
