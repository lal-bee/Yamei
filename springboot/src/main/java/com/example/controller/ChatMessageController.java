package com.example.controller;

import com.example.common.Result;
import com.example.entity.ChatMessage;
import com.example.service.ChatMessageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 聊天消息Controller - 长轮询实现
 */
@RestController
@RequestMapping("/chat")
public class ChatMessageController {

    @Resource
    private ChatMessageService chatMessageService;

    private Integer toInt(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).intValue();
        return Integer.parseInt(obj.toString());
    }

    /**
     * 发送用户消息
     */
    @PostMapping("/sendUser")
    public Result sendUserMessage(@RequestBody Map<String, Object> params) {
        Integer userId = toInt(params.get("userId"));
        String content = (String) params.get("content");
        chatMessageService.sendUserMessage(userId, content);
        return Result.success();
    }

    /**
     * 发送管理员消息
     */
    @PostMapping("/sendAdmin")
    public Result sendAdminMessage(@RequestBody Map<String, Object> params) {
        Integer userId = toInt(params.get("userId"));
        Integer adminId = toInt(params.get("adminId"));
        String content = (String) params.get("content");
        chatMessageService.sendAdminMessage(userId, adminId, content);
        return Result.success();
    }

    /**
     * 获取用户聊天记录
     */
    @GetMapping("/history")
    public Result getHistory(@RequestParam Integer userId) {
        List<ChatMessage> list = chatMessageService.selectByUserId(userId);
        return Result.success(list);
    }

    /**
     * 长轮询获取新消息
     */
    @GetMapping("/poll")
    public Result pollMessages(@RequestParam Integer userId,
                               @RequestParam(defaultValue = "0") Integer lastId,
                               @RequestParam(defaultValue = "30") Integer timeout) {
        List<ChatMessage> messages = chatMessageService.pollNewMessages(userId, lastId, timeout);
        return Result.success(messages);
    }

    /**
     * 标记消息已读（用户端）
     */
    @PutMapping("/readByUser")
    public Result markAsReadByUser(@RequestParam Integer userId) {
        chatMessageService.markAsReadByUser(userId);
        return Result.success();
    }

    /**
     * 标记消息已读（管理员端）
     */
    @PutMapping("/readByAdmin")
    public Result markAsReadByAdmin(@RequestParam Integer userId) {
        chatMessageService.markAsReadByAdmin(userId);
        return Result.success();
    }

    /**
     * 获取用户未读消息数
     */
    @GetMapping("/unreadCount")
    public Result getUnreadCount(@RequestParam Integer userId) {
        int count = chatMessageService.countUnreadByUser(userId);
        return Result.success(count);
    }

    /**
     * 获取用户聊天列表（管理员端）
     */
    @GetMapping("/userList")
    public Result getUserChatList() {
        List<Map<String, Object>> list = chatMessageService.getUserChatList();
        return Result.success(list);
    }
}

/**
 * 聊天消息Controller - 小程序端接口
 */
@RestController
@RequestMapping("/chatMessage")
class ChatMessageMiniController {

    @Resource
    private ChatMessageService chatMessageService;

    @GetMapping("/selectByUser")
    public Result selectByUser(@RequestParam Integer userId) {
        List<ChatMessage> list = chatMessageService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/poll")
    public Result poll(@RequestParam Integer userId, @RequestParam(defaultValue = "0") Integer lastId) {
        List<ChatMessage> messages = chatMessageService.pollNewMessages(userId, lastId, 3);
        return Result.success(messages);
    }

    @PostMapping("/send")
    public Result send(@RequestBody ChatMessage message) {
        chatMessageService.sendUserMessage(message.getUserId(), message.getContent());
        return Result.success();
    }
}
