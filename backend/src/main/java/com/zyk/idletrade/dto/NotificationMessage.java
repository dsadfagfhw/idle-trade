package com.zyk.idletrade.dto;

/**
 * 站内通知消息：经 RabbitMQ 异步投递，最终由 WebSocket 推送给 userId 对应用户。
 *
 * @param userId  接收通知的用户 ID
 * @param type    通知类型（如 ORDER）
 * @param title   标题
 * @param content 正文
 */
public record NotificationMessage(Long userId, String type, String title, String content) {
}
