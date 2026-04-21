package com.example.mapper;

import com.example.entity.ChatMessage;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 聊天消息Mapper
 */
public interface ChatMessageMapper {

    int insert(ChatMessage chatMessage);

    int deleteById(Integer id);

    List<ChatMessage> selectByUserId(Integer userId);

    List<ChatMessage> selectNewMessages(@Param("userId") Integer userId, @Param("lastId") Integer lastId);

    @Update("update chat_message set is_read = 1 where user_id = #{userId} and sender_type = 'admin'")
    int markAsReadByUser(Integer userId);

    @Update("update chat_message set is_read = 1 where user_id = #{userId} and sender_type = 'user'")
    int markAsReadByAdmin(Integer userId);

    @Select("select count(*) from chat_message where user_id = #{userId} and sender_type = 'admin' and is_read = 0")
    int countUnreadByUser(Integer userId);

    // 获取所有用户的最新消息（用于客服列表）
    List<Map<String, Object>> selectUserChatList();
}
