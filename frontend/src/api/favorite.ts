import request from './request'
import type { Goods, PageResult } from '@/types'

export function addFavorite(goodsId: number) {
  return request.post<unknown, void>(`/favorite/${goodsId}`)
}

export function removeFavorite(goodsId: number) {
  return request.delete<unknown, void>(`/favorite/${goodsId}`)
}

export function checkFavorite(goodsId: number) {
  return request.get<unknown, boolean>(`/favorite/check/${goodsId}`)
}

export function pageMyFavorites(params: { pageNum?: number; pageSize?: number }) {
  return request.get<unknown, PageResult<Goods>>('/favorite/my', { params })
}
