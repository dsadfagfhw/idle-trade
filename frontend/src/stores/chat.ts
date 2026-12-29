import { defineStore } from 'pinia'
import { ref } from 'vue'
import { unreadCount } from '@/api/message'

export const useChatStore = defineStore('chat', () => {
  const unread = ref(0)

  async function refreshUnread() {
    try {
      unread.value = await unreadCount()
    } catch {
      // 未登录或请求失败时忽略
    }
  }

  function resetUnread() {
    unread.value = 0
  }

  return { unread, refreshUnread, resetUnread }
})
