package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkImageMapper {

    @Insert("INSERT INTO work_images (work_id, url, sort_order) VALUES (#{workId}, #{url}, #{sortOrder})")
    int insert(@Param("workId") Long workId, @Param("url") String url, @Param("sortOrder") int sortOrder);

    @Select("SELECT url FROM work_images WHERE work_id=#{workId} ORDER BY sort_order")
    List<String> findUrlsByWorkId(Long workId);

    @Delete("DELETE FROM work_images WHERE work_id=#{workId}")
    int deleteByWorkId(Long workId);
}
