import request from './request'
import type { Order, PageResult } from '@/types'

export function createOrder(data: { goodsId: number; remark?: string }) {
  return request.post<unknown, Order>('/order', data)
}

export function payOrder(id: number) {
  return request.post<unknown, void>(`/order/${id}/pay`)
}

export function shipOrder(id: number) {
  return request.post<unknown, void>(`/order/${id}/ship`)
}

export function confirmOrder(id: number) {
  return request.post<unknown, void>(`/order/${id}/confirm`)
}

export function cancelOrder(id: number) {
  return request.post<unknown, void>(`/order/${id}/cancel`)
}

export function pageMyOrders(params: { pageNum?: number; pageSize?: number }) {
  return request.get<unknown, PageResult<Order>>('/order/my', { params })
}

export function pageSoldOrders(params: { pageNum?: number; pageSize?: number }) {
  return request.get<unknown, PageResult<Order>>('/order/sold', { params })
}
