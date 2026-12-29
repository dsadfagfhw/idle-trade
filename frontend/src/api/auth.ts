import request from './request'
import type { LoginResponse, UserInfo } from '@/types'

export interface LoginPayload {
  username: string
  password: string
}

export interface RegisterPayload {
  username: string
  password: string
  nickname?: string
}

export function login(data: LoginPayload) {
  return request.post<unknown, LoginResponse>('/auth/login', data)
}

export function register(data: RegisterPayload) {
  return request.post<unknown, LoginResponse>('/auth/register', data)
}

export function getMe() {
  return request.get<unknown, UserInfo>('/auth/me')
}
