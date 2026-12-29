package com.zyk.idletrade.websocket;

/**
 * WebSocket 推送事件统一封装：type 区分事件类型，data 携带业务数据。
 * type 取值：MESSAGE（新聊天消息）、NOTIFY（通知，预留）
 */
public record WsEvent(String type, Object data) {

    public static WsEvent message(Object message) {
        return new WsEvent("MESSAGE", message);
    }

    public static WsEvent notify(Object payload) {
        return new WsEvent("NOTIFY", payload);
    }
}
