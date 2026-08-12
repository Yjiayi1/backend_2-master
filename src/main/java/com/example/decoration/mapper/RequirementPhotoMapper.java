package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RequirementPhotoMapper {

    @Insert("INSERT INTO requirement_photos (requirement_id, url) VALUES (#{requirementId}, #{url})")
    int insert(@Param("requirementId") Long requirementId, @Param("url") String url);

    @Select("SELECT url FROM requirement_photos WHERE requirement_id=#{requirementId}")
    List<String> findByRequirementId(Long requirementId);
}
