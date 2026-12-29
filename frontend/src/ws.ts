// WebSocket 客户端：单例连接 + 事件订阅 + 断线重连
// token 走 URL 查询参数（浏览器原生 WebSocket 无法自定义请求头）

export interface WsEvent {
  type: string
  data: unknown
}

type Listener = (event: WsEvent) => void

let socket: WebSocket | null = null
const listeners = new Set<Listener>()
let reconnectTimer: number | undefined
let retryCount = 0
let manuallyClosed = false

export function connectWs() {
  const token = localStorage.getItem('token')
  if (!token || socket) return
  manuallyClosed = false
  const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
  const url = `${protocol}://${location.host}/ws?token=${encodeURIComponent(token)}`
  socket = new WebSocket(url)

  socket.onopen = () => {
    retryCount = 0
  }
  socket.onmessage = (e) => {
    try {
      const event = JSON.parse(e.data) as WsEvent
      const snapshot = Array.from(listeners)
      snapshot.forEach((fn) => fn(event))
    } catch {
      // 忽略无法解析的消息
    }
  }
  socket.onclose = () => {
    socket = null
    if (!manuallyClosed) scheduleReconnect()
  }
  socket.onerror = () => {
    // onclose 会跟进处理
  }
}

function scheduleReconnect() {
  if (reconnectTimer) return
  const delay = Math.min(1000 * 2 ** retryCount, 30000)
  retryCount += 1
  reconnectTimer = window.setTimeout(() => {
    reconnectTimer = undefined
    connectWs()
  }, delay)
}

export function disconnectWs() {
  manuallyClosed = true
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = undefined
  }
  socket?.close()
  socket = null
}

/** 订阅 WebSocket 事件，返回取消订阅函数 */
export function onWsMessage(fn: Listener): () => void {
  listeners.add(fn)
  return () => {
    listeners.delete(fn)
  }
}
