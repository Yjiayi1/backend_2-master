package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeamTagMapper {

    @Insert("INSERT INTO team_tags (team_id, tag) VALUES (#{teamId}, #{tag})")
    int insert(@Param("teamId") Long teamId, @Param("tag") String tag);

    @Select("SELECT tag FROM team_tags WHERE team_id=#{teamId}")
    List<String> findByTeamId(Long teamId);

    @Delete("DELETE FROM team_tags WHERE team_id=#{teamId}")
    int deleteByTeamId(Long teamId);
}
