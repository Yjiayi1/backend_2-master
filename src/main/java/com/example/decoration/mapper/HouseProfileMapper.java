package com.example.decoration.mapper;

import com.example.decoration.entity.HouseProfile;

import org.apache.ibatis.annotations.*;

@Mapper
public interface HouseProfileMapper {

    @Select("SELECT * FROM house_profiles WHERE user_id=#{userId}")
    HouseProfile findByUserId(Long userId);

    @Insert("INSERT INTO house_profiles (user_id, address, area, house_type, floor, has_elevator, decoration_status) VALUES (#{userId}, #{address}, #{area}, #{houseType}, #{floor}, #{hasElevator}, #{decorationStatus})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HouseProfile profile);

    @Update("UPDATE house_profiles SET address=#{address}, area=#{area}, house_type=#{houseType}, floor=#{floor}, has_elevator=#{hasElevator}, decoration_status=#{decorationStatus}, updated_at=CURRENT_TIMESTAMP WHERE user_id=#{userId}")
    int update(HouseProfile profile);
}
