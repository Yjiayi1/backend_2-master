package com.example.decoration.mapper;

import com.example.decoration.entity.Cooperation;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CooperationMapper {

    @Insert("INSERT INTO cooperations (initiator_id, initiator_role, target_id, target_type, client_id, team_id, requirement_id, message, status) VALUES (#{initiatorId}, #{initiatorRole}, #{targetId}, #{targetType}, #{clientId}, #{teamId}, #{requirementId}, #{message}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Cooperation cooperation);

    @Select("SELECT * FROM cooperations WHERE id = #{id}")
    Cooperation findById(Long id);

    @Select("SELECT COUNT(*) FROM cooperations WHERE initiator_id = #{initiatorId} AND target_id = #{targetId} AND (requirement_id = #{requirementId} OR (#{requirementId} IS NULL AND requirement_id IS NULL)) AND status = 'pending'")
    int countPending(@Param("initiatorId") Long initiatorId, @Param("targetId") Long targetId, @Param("requirementId") Long requirementId);

    @Update("UPDATE cooperations SET status = #{status}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    List<Cooperation> findByUser(@Param("userId") Long userId, @Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countByUser(@Param("userId") Long userId, @Param("status") String status);

    Cooperation findLatestBetween(@Param("userId") Long userId, @Param("targetId") Long targetId, @Param("requirementId") Long requirementId);

    @Select("SELECT * FROM cooperations WHERE requirement_id = #{requirementId} AND target_type = 'designer' AND status = 'accepted' LIMIT 1")
    Cooperation findAcceptedDesignerByRequirementId(@Param("requirementId") Long requirementId);
}
