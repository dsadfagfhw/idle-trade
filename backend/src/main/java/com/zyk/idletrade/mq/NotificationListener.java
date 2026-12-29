package com.zyk.idletrade.mq;

import com.zyk.idletrade.config.RabbitMQConfig;
import com.zyk.idletrade.dto.NotificationMessage;
import com.zyk.idletrade.websocket.ChatWebSocketHandler;
import com.zyk.idletrade.websocket.WsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 通知消费者：从 notify 队列取消息，经 WebSocket 实时推送给目标用户。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final ChatWebSocketHandler chatWebSocketHandler;

    @RabbitListener(queues = RabbitMQConfig.NOTIFY_QUEUE)
    public void onNotification(NotificationMessage message) {
        log.info("消费通知：userId={}, type={}, content={}", message.userId(), message.type(), message.content());
        chatWebSocketHandler.pushToUser(message.userId(), WsEvent.notify(message));
    }
}
