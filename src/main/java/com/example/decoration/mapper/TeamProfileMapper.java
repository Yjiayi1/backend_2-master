package com.example.decoration.mapper;

import com.example.decoration.entity.TeamProfile;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeamProfileMapper {

    @Select("SELECT * FROM team_profiles WHERE user_id = #{userId}")
    TeamProfile findByUserId(Long userId);

    @Select("SELECT * FROM team_profiles WHERE published = 1 ORDER BY case_count DESC LIMIT #{offset}, #{pageSize}")
    List<TeamProfile> findPublished(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM team_profiles WHERE published = 1")
    long countPublished();

    @Insert("INSERT INTO team_profiles (user_id, company_name, description, slogan, city, team_size, case_count, published) VALUES (#{userId}, #{companyName}, #{description}, #{slogan}, #{city}, #{teamSize}, #{caseCount}, #{published})")
    int insert(TeamProfile profile);

    @Update("UPDATE team_profiles SET company_name=#{companyName}, description=#{description}, slogan=#{slogan}, city=#{city}, team_size=#{teamSize}, case_count=#{caseCount}, published=#{published} WHERE user_id=#{userId}")
    int update(TeamProfile profile);
}
