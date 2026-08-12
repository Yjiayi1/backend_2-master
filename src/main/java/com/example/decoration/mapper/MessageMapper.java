package com.example.decoration.mapper;

import com.example.decoration.entity.Message;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageMapper {

    @Insert("INSERT INTO messages (consultation_id, sender_id, content, type, attachments, is_read) VALUES (#{consultationId}, #{senderId}, #{content}, #{type}, #{attachments}, #{isRead})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Message message);

    @Select("SELECT m.*, u.nickname as sender_name, u.avatar as sender_avatar FROM messages m LEFT JOIN users u ON m.sender_id = u.id WHERE m.consultation_id=#{consultationId} ORDER BY m.created_at ASC LIMIT #{offset}, #{pageSize}")
    List<Message> findByConsultationId(@Param("consultationId") Long consultationId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM messages WHERE consultation_id=#{consultationId}")
    long countByConsultationId(Long consultationId);

    @Update("UPDATE messages SET is_read=1 WHERE consultation_id=#{consultationId} AND sender_id!=#{userId} AND is_read=0")
    int markReadByConsultation(@Param("consultationId") Long consultationId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM messages m JOIN consultations c ON m.consultation_id=c.id WHERE ((c.client_id=#{userId}) OR (c.target_id=#{userId})) AND m.sender_id!=#{userId} AND m.is_read=0")
    long countUnread(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM messages WHERE consultation_id=#{consultationId} AND sender_id!=#{userId} AND is_read=0")
    long countUnreadByConsultationId(@Param("consultationId") Long consultationId, @Param("userId") Long userId);

    @Delete("DELETE FROM messages WHERE consultation_id=#{consultationId}")
    int deleteByConsultationId(Long consultationId);
}
