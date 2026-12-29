import request from './request'
import type { Goods, PageResult } from '@/types'

export interface GoodsQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  categoryId?: number
}

export interface GoodsCreatePayload {
  categoryId: number
  title: string
  description?: string
  price: number
  originalPrice?: number
  condition?: string
  images: string[]
  location?: string
}

export function pageGoods(params: GoodsQuery) {
  return request.get<unknown, PageResult<Goods>>('/goods', { params })
}

export function getGoods(id: number) {
  return request.get<unknown, Goods>(`/goods/${id}`)
}

export function createGoods(data: GoodsCreatePayload) {
  return request.post<unknown, Goods>('/goods', data)
}

export function pageMyGoods(params: { pageNum?: number; pageSize?: number }) {
  return request.get<unknown, PageResult<Goods>>('/goods/my', { params })
}

export function deleteGoods(id: number) {
  return request.delete<unknown, void>(`/goods/${id}`)
}
