package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface TeamCaseMapper {

    @Insert("INSERT INTO team_cases (team_id, title, description) VALUES (#{teamId}, #{title}, #{description})")
    int insert(@Param("teamId") Long teamId, @Param("title") String title, @Param("description") String description);

    @Select("SELECT LAST_INSERT_ID()")
    Long lastInsertId();

    @Select("SELECT * FROM team_cases WHERE team_id=#{teamId} ORDER BY created_at DESC")
    List<Map<String, Object>> findByTeamId(Long teamId);

    @Select("SELECT * FROM team_cases WHERE id=#{id}")
    Map<String, Object> findById(Long id);

    @Update("UPDATE team_cases SET title=#{title}, description=#{description} WHERE id=#{id}")
    int update(@Param("id") Long id, @Param("title") String title, @Param("description") String description);

    @Delete("DELETE FROM team_cases WHERE id=#{id}")
    int deleteById(Long id);
}
