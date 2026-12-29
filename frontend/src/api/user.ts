import request from './request'
import type { Goods, PageResult, UserProfile } from '@/types'

export function getUserProfile(id: number) {
  return request.get<unknown, UserProfile>(`/user/${id}`)
}

export function getUserGoods(id: number, params: { pageNum?: number; pageSize?: number }) {
  return request.get<unknown, PageResult<Goods>>(`/user/${id}/goods`, { params })
}
