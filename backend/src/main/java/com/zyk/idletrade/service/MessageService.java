package com.zyk.idletrade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zyk.idletrade.dto.ConversationVO;
import com.zyk.idletrade.dto.MessageSendRequest;
import com.zyk.idletrade.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {

    Message sendMessage(Long senderId, MessageSendRequest request);

    List<ConversationVO> listConversations(Long userId);

    List<Message> listWithUser(Long userId, Long otherUserId, Long goodsId);

    void markRead(Long userId, Long otherUserId, Long goodsId);

    long unreadCount(Long userId);
}
