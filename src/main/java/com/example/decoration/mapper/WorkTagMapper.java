package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkTagMapper {

    @Insert("INSERT INTO work_tags (work_id, tag) VALUES (#{workId}, #{tag})")
    int insert(@Param("workId") Long workId, @Param("tag") String tag);

    @Select("SELECT tag FROM work_tags WHERE work_id=#{workId}")
    List<String> findByWorkId(Long workId);

    @Delete("DELETE FROM work_tags WHERE work_id=#{workId}")
    int deleteByWorkId(Long workId);
}
