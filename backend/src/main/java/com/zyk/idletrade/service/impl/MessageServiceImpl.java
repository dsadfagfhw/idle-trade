package com.zyk.idletrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zyk.idletrade.common.exception.BusinessException;
import com.zyk.idletrade.common.result.ResultCode;
import com.zyk.idletrade.dto.ConversationVO;
import com.zyk.idletrade.dto.MessageSendRequest;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.entity.Message;
import com.zyk.idletrade.entity.User;
import com.zyk.idletrade.mapper.GoodsMapper;
import com.zyk.idletrade.mapper.MessageMapper;
import com.zyk.idletrade.mapper.UserMapper;
import com.zyk.idletrade.service.MessageService;
import com.zyk.idletrade.websocket.ChatWebSocketHandler;
import com.zyk.idletrade.websocket.WsEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final ChatWebSocketHandler chatWebSocketHandler;

    @Override
    public Message sendMessage(Long senderId, MessageSendRequest request) {
        if (request.getReceiverId().equals(senderId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "不能给自己发消息");
        }
        if (userMapper.selectById(request.getReceiverId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (goodsMapper.selectById(request.getGoodsId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(request.getReceiverId());
        message.setGoodsId(request.getGoodsId());
        message.setContent(request.getContent());
        message.setIsRead(0);
        save(message);
        // 实时推送：接收方 + 发送方（多端同步）
        WsEvent event = WsEvent.message(message);
        chatWebSocketHandler.pushToUser(message.getReceiverId(), event);
        chatWebSocketHandler.pushToUser(message.getSenderId(), event);
        return message;
    }

    @Override
    public List<ConversationVO> listConversations(Long userId) {
        // 与我有关的所有消息，按时间倒序
        List<Message> messages = list(new LambdaQueryWrapper<Message>()
                .and(w -> w.eq(Message::getSenderId, userId).or().eq(Message::getReceiverId, userId))
                .orderByDesc(Message::getCreateTime));

        // 按 (对方用户, 商品) 分组，取最新一条 + 未读数
        Map<String, ConversationVO> map = new LinkedHashMap<>();
        for (Message m : messages) {
            Long otherId = m.getSenderId().equals(userId) ? m.getReceiverId() : m.getSenderId();
            String key = otherId + ":" + m.getGoodsId();
            ConversationVO vo = map.get(key);
            if (vo == null) {
                vo = ConversationVO.builder()
                        .userId(otherId)
                        .goodsId(m.getGoodsId())
                        .lastMessage(m.getContent())
                        .lastTime(m.getCreateTime())
                        .unreadCount(0)
                        .build();
                map.put(key, vo);
            }
            if (m.getReceiverId().equals(userId) && (m.getIsRead() == null || m.getIsRead() == 0)) {
                vo.setUnreadCount(vo.getUnreadCount() + 1);
            }
        }

        List<ConversationVO> result = new ArrayList<>(map.values());
        fillUserAndGoods(result);
        return result;
    }

    @Override
    public List<Message> listWithUser(Long userId, Long otherUserId, Long goodsId) {
        return list(new LambdaQueryWrapper<Message>()
                .eq(Message::getGoodsId, goodsId)
                .and(w -> w
                        .and(w2 -> w2.eq(Message::getSenderId, userId).eq(Message::getReceiverId, otherUserId))
                        .or(w2 -> w2.eq(Message::getSenderId, otherUserId).eq(Message::getReceiverId, userId)))
                .orderByAsc(Message::getCreateTime));
    }

    @Override
    public void markRead(Long userId, Long otherUserId, Long goodsId) {
        update(new LambdaUpdateWrapper<Message>()
                .eq(Message::getGoodsId, goodsId)
                .eq(Message::getSenderId, otherUserId)
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));
    }

    @Override
    public long unreadCount(Long userId) {
        return count(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0));
    }

    private void fillUserAndGoods(List<ConversationVO> list) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> userIds = list.stream().map(ConversationVO::getUserId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        List<Long> goodsIds = list.stream().map(ConversationVO::getGoodsId).filter(Objects::nonNull).distinct().toList();
        Map<Long, Goods> goodsMap = goodsIds.isEmpty() ? Map.of()
                : goodsMapper.selectBatchIds(goodsIds).stream()
                        .collect(Collectors.toMap(Goods::getId, g -> g));

        for (ConversationVO vo : list) {
            User u = userMap.get(vo.getUserId());
            if (u != null) {
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
            }
            Goods g = goodsMap.get(vo.getGoodsId());
            if (g != null) {
                vo.setGoodsTitle(g.getTitle());
                vo.setGoodsImage(g.getImages());
            }
        }
    }
}
