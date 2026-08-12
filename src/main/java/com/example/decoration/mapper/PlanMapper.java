package com.example.decoration.mapper;

import com.example.decoration.entity.Plan;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PlanMapper {

    @Insert("INSERT INTO plans (requirement_id, designer_id, title, description, price, status) VALUES (#{requirementId}, #{designerId}, #{title}, #{description}, #{price}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Plan plan);

    @Select("SELECT * FROM plans WHERE id=#{id}")
    Plan findById(Long id);

    @Select("SELECT * FROM plans WHERE requirement_id=#{requirementId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Plan> findByRequirementId(@Param("requirementId") Long requirementId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM plans WHERE requirement_id=#{requirementId}")
    long countByRequirementId(Long requirementId);

    @Select("SELECT * FROM plans WHERE designer_id=#{designerId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Plan> findByDesignerId(@Param("designerId") Long designerId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM plans WHERE designer_id=#{designerId}")
    long countByDesignerId(Long designerId);

    @Update("UPDATE plans SET status=#{status}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE plans SET final_version_id=#{versionId}, status='confirmed', updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateFinalVersion(@Param("id") Long id, @Param("versionId") Long versionId);
}
