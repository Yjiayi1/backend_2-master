package com.example.decoration.mapper;

import com.example.decoration.entity.Consultation;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ConsultationMapper {

    @Insert("INSERT INTO consultations (client_id, target_type, target_id, requirement_id, title, status) VALUES (#{clientId}, #{targetType}, #{targetId}, #{requirementId}, #{title}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Consultation consultation);

    @Select("SELECT * FROM consultations WHERE id=#{id}")
    Consultation findById(Long id);

    @Select("SELECT * FROM consultations WHERE client_id=#{clientId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Consultation> findByClientId(@Param("clientId") Long clientId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM consultations WHERE client_id=#{clientId}")
    long countByClientId(Long clientId);

    @Select("SELECT * FROM consultations WHERE target_type=#{targetType} AND target_id=#{targetId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Consultation> findByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM consultations WHERE target_type=#{targetType} AND target_id=#{targetId}")
    long countByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Update("UPDATE consultations SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM consultations WHERE target_type=#{targetType} AND target_id=#{targetId} AND status='open'")
    long countOpenByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    List<Consultation> findByCondition(@Param("userId") Long userId, @Param("role") String role,
                                       @Param("type") String type, @Param("status") String status,
                                       @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countByCondition(@Param("userId") Long userId, @Param("role") String role,
                          @Param("type") String type, @Param("status") String status);

    @Delete("DELETE FROM consultations WHERE id=#{id}")
    int deleteById(Long id);
}
