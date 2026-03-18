package com.yoyo.studyroom.controller;

import com.yoyo.studyroom.dto.UserPreferenceDTO;
import com.yoyo.studyroom.dto.UserProfileDTO;
import com.yoyo.studyroom.service.UserService;
import com.yoyo.studyroom.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取个人信息
     */
    @GetMapping("/profile")
    public Result<UserProfileDTO> getProfile(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(userService.getProfile(userId));
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(Authentication authentication, @RequestBody UserProfileDTO profileDTO) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updateProfile(userId, profileDTO);
        return Result.success("更新成功", null);
    }

    /**
     * 获取用户偏好
     */
    @GetMapping("/preference")
    public Result<UserPreferenceDTO> getPreference(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(userService.getPreference(userId));
    }

    /**
     * 更新用户偏好
     */
    @PutMapping("/preference")
    public Result<Void> updatePreference(Authentication authentication, @RequestBody UserPreferenceDTO preferenceDTO) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updatePreference(userId, preferenceDTO);
        return Result.success("更新成功", null);
    }
}
