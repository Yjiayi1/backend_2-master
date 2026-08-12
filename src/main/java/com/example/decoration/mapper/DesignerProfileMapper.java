package com.example.decoration.mapper;

import com.example.decoration.entity.DesignerProfile;

import org.apache.ibatis.annotations.*;

@Mapper
public interface DesignerProfileMapper {

    @Select("SELECT * FROM designer_profiles WHERE user_id = #{userId}")
    DesignerProfile findByUserId(Long userId);

    @Insert("INSERT INTO designer_profiles (user_id, bio, skills) VALUES (#{userId}, #{bio}, #{skills})")
    int insert(DesignerProfile profile);

    @Update("UPDATE designer_profiles SET bio=#{bio}, skills=#{skills}, rating=#{rating} WHERE user_id=#{userId}")
    int update(DesignerProfile profile);
}
