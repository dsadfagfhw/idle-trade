import request from './request'
import type { Category } from '@/types'

export function listCategories() {
  return request.get<unknown, Category[]>('/category')
}
