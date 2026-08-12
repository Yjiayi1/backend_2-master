package com.example.decoration.mapper;

import com.example.decoration.entity.Requirement;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RequirementMapper {

    @Insert("INSERT INTO requirements (client_id, area, house_type, style, budget_min, budget_max, expected_duration, status) VALUES (#{clientId}, #{area}, #{houseType}, #{style}, #{budgetMin}, #{budgetMax}, #{expectedDuration}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Requirement requirement);

    @Select("SELECT * FROM requirements WHERE id=#{id}")
    Requirement findById(Long id);

    @Select("SELECT * FROM requirements WHERE client_id=#{clientId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Requirement> findByClientId(@Param("clientId") Long clientId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM requirements WHERE client_id=#{clientId}")
    long countByClientId(Long clientId);

    @Select("SELECT * FROM requirements WHERE status='open' ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Requirement> findOpen(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM requirements WHERE status='open'")
    long countOpen();

    List<Requirement> findByCondition(@Param("clientId") Long clientId, @Param("role") String role,
                                      @Param("status") String status, @Param("teamId") Long teamId,
                                      @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countByCondition(@Param("clientId") Long clientId, @Param("role") String role,
                          @Param("status") String status, @Param("teamId") Long teamId);

    @Update("UPDATE requirements SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE requirements SET area=#{area}, house_type=#{houseType}, style=#{style}, budget_min=#{budgetMin}, budget_max=#{budgetMax}, expected_duration=#{expectedDuration} WHERE id=#{id}")
    int update(Requirement requirement);

    @Delete("DELETE FROM requirements WHERE id=#{id}")
    int deleteById(Long id);
}
