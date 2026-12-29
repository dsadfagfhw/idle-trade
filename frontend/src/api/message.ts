import request from './request'
import type { Conversation, Message } from '@/types'

export function sendMessage(data: { receiverId: number; goodsId: number; content: string }) {
  return request.post<unknown, Message>('/message', data)
}

export function listConversations() {
  return request.get<unknown, Conversation[]>('/message/conversations')
}

export function listMessages(userId: number, goodsId: number) {
  return request.get<unknown, Message[]>('/message/with', { params: { userId, goodsId } })
}

export function markRead(userId: number, goodsId: number) {
  return request.post<unknown, void>('/message/read', null, { params: { userId, goodsId } })
}

export function unreadCount() {
  return request.get<unknown, number>('/message/unread')
}
