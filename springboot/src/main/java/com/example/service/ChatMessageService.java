package com.example.service;

import com.example.entity.ChatMessage;
import com.example.mapper.ChatMessageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 聊天消息Service - 长轮询实现
 */
@Service
public class ChatMessageService {

    @Resource
    private ChatMessageMapper chatMessageMapper;

    public void add(ChatMessage chatMessage) {
        if (chatMessage.getIsRead() == null) {
            chatMessage.setIsRead(0);
        }
        chatMessageMapper.insert(chatMessage);
    }

    public void deleteById(Integer id) {
        chatMessageMapper.deleteById(id);
    }

    public List<ChatMessage> selectByUserId(Integer userId) {
        return chatMessageMapper.selectByUserId(userId);
    }

    /**
     * 长轮询获取新消息
     * @param userId 用户ID
     * @param lastId 最后一条消息ID
     * @param timeout 超时时间（秒）
     * @return 新消息列表
     */
    public List<ChatMessage> pollNewMessages(Integer userId, Integer lastId, int timeout) {
        long startTime = System.currentTimeMillis();
        long timeoutMillis = timeout * 1000L;
        
        while (System.currentTimeMillis() - startTime < timeoutMillis) {
            List<ChatMessage> messages = chatMessageMapper.selectNewMessages(userId, lastId);
            if (!messages.isEmpty()) {
                return messages;
            }
            try {
                Thread.sleep(1000); // 每秒检查一次
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return List.of();
    }

    public void markAsReadByUser(Integer userId) {
        chatMessageMapper.markAsReadByUser(userId);
    }

    public void markAsReadByAdmin(Integer userId) {
        chatMessageMapper.markAsReadByAdmin(userId);
    }

    public int countUnreadByUser(Integer userId) {
        return chatMessageMapper.countUnreadByUser(userId);
    }

    /**
     * 获取用户聊天列表（管理员端）
     */
    public List<Map<String, Object>> getUserChatList() {
        return chatMessageMapper.selectUserChatList();
    }

    /**
     * 发送用户消息
     */
    public void sendUserMessage(Integer userId, String content) {
        ChatMessage message = new ChatMessage();
        message.setUserId(userId);
        message.setContent(content);
        message.setSenderType("user");
        message.setIsRead(0);
        chatMessageMapper.insert(message);
    }

    /**
     * 发送管理员消息
     */
    public void sendAdminMessage(Integer userId, Integer adminId, String content) {
        ChatMessage message = new ChatMessage();
        message.setUserId(userId);
        message.setAdminId(adminId);
        message.setContent(content);
        message.setSenderType("admin");
        message.setIsRead(0);
        chatMessageMapper.insert(message);
    }
}
