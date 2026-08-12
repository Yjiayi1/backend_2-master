package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NodePhotoMapper {

    @Insert("INSERT INTO node_photos (node_id, url) VALUES (#{nodeId}, #{url})")
    int insert(@Param("nodeId") Long nodeId, @Param("url") String url);

    @Select("SELECT url FROM node_photos WHERE node_id=#{nodeId}")
    List<String> findByNodeId(Long nodeId);
}
