package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.HouseProfile;
import com.example.decoration.entity.User;
import com.example.decoration.entity.Work;
import com.example.decoration.mapper.HouseProfileMapper;
import com.example.decoration.service.DesignService;
import com.example.decoration.service.UserService;

import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final DesignService designService;
    private final HouseProfileMapper houseProfileMapper;

    public UserController(UserService userService, DesignService designService, HouseProfileMapper houseProfileMapper) {
        this.userService = userService;
        this.designService = designService;
        this.houseProfileMapper = houseProfileMapper;
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordRequest req) {
        userService.changePassword(UserContext.getUserId(), req.getOldPassword(), req.getNewPassword());
        return Result.success();
    }

    @GetMapping("/profile")
    public Result<User> getProfile() {
        User user = userService.getProfile(UserContext.getUserId());
        return Result.success(user);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody User user) {
        user.setId(UserContext.getUserId());
        userService.updateProfile(user);
        return Result.success();
    }

    @GetMapping("/favorites")
    @RequireRole({"client"})
    public Result<PageResult<Work>> myFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Work> result = designService.myFavorites(UserContext.getUserId(), page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/house-profile")
    @RequireRole({"client"})
    public Result<HouseProfile> getHouseProfile() {
        HouseProfile profile = houseProfileMapper.findByUserId(UserContext.getUserId());
        return Result.success(profile);
    }

    @PutMapping("/house-profile")
    @RequireRole({"client"})
    public Result<Void> updateHouseProfile(@RequestBody HouseProfile profile) {
        Long userId = UserContext.getUserId();
        profile.setUserId(userId);
        HouseProfile existing = houseProfileMapper.findByUserId(userId);
        if (existing == null) {
            houseProfileMapper.insert(profile);
        } else {
            houseProfileMapper.update(profile);
        }
        return Result.success();
    }

    @Data
    public static class ChangePasswordRequest {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;
        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }
}
