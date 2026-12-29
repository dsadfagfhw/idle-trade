package com.zyk.idletrade.controller;

import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.dto.ConversationVO;
import com.zyk.idletrade.dto.MessageSendRequest;
import com.zyk.idletrade.entity.Message;
import com.zyk.idletrade.security.SecurityUtil;
import com.zyk.idletrade.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public Result<Message> send(@Valid @RequestBody MessageSendRequest request) {
        return Result.ok(messageService.sendMessage(SecurityUtil.getCurrentUserId(), request));
    }

    @GetMapping("/conversations")
    public Result<List<ConversationVO>> conversations() {
        return Result.ok(messageService.listConversations(SecurityUtil.getCurrentUserId()));
    }

    @GetMapping("/with")
    public Result<List<Message>> with(@RequestParam Long userId, @RequestParam Long goodsId) {
        return Result.ok(messageService.listWithUser(SecurityUtil.getCurrentUserId(), userId, goodsId));
    }

    @PostMapping("/read")
    public Result<Void> read(@RequestParam Long userId, @RequestParam Long goodsId) {
        messageService.markRead(SecurityUtil.getCurrentUserId(), userId, goodsId);
        return Result.ok();
    }

    @GetMapping("/unread")
    public Result<Long> unread() {
        return Result.ok(messageService.unreadCount(SecurityUtil.getCurrentUserId()));
    }
}
