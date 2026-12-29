export interface UserInfo {
  id: number
  username: string
  nickname?: string
  avatar?: string
  phone?: string
  status?: number
  createTime?: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  nickname?: string
  avatar?: string
}

export interface UserProfile {
  id: number
  username: string
  nickname?: string
  avatar?: string
  createTime?: string
  goodsCount: number
}

export interface Category {
  id: number
  name: string
  parentId: number
  sort: number
}

export interface Goods {
  id: number
  userId: number
  categoryId: number
  title: string
  description?: string
  price: number
  originalPrice?: number
  condition?: string
  images?: string
  status: number
  viewCount: number
  location?: string
  aiSummary?: string
  aiValuation?: string
  createTime?: string
  updateTime?: string
}

export interface Order {
  id: number
  orderNo: string
  goodsId: number
  buyerId: number
  sellerId: number
  price: number
  status: number
  remark?: string
  createTime?: string
  goodsTitle: string
  goodsImage?: string
}

export interface Message {
  id: number
  senderId: number
  receiverId: number
  goodsId: number
  content: string
  isRead: number
  createTime?: string
}

export interface Conversation {
  userId: number
  nickname?: string
  avatar?: string
  goodsId: number
  goodsTitle?: string
  goodsImage?: string
  lastMessage: string
  lastTime?: string
  unreadCount: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}
