package com.yoyo.studyroom.controller;

import com.yoyo.studyroom.dto.CheckInRequest;
import com.yoyo.studyroom.dto.StudyStatsVO;
import com.yoyo.studyroom.entity.CheckIn;
import com.yoyo.studyroom.service.CheckInService;
import com.yoyo.studyroom.util.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    /**
     * 签到
     */
    @PostMapping("/checkin")
    public Result<CheckIn> checkIn(Authentication authentication,
                                    @Valid @RequestBody CheckInRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("签到成功", checkInService.checkIn(userId, request.getRoomId()));
    }

    /**
     * 签退
     */
    @PostMapping("/checkout")
    public Result<CheckIn> checkOut(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("签退成功", checkInService.checkOut(userId));
    }

    /**
     * 获取当前签到状态
     */
    @GetMapping("/checkin/current")
    public Result<CheckIn> getCurrentCheckIn(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(checkInService.getCurrentCheckIn(userId));
    }

    /**
     * 获取学习统计
     */
    @GetMapping("/stats/study-time")
    public Result<StudyStatsVO> getStudyStats(Authentication authentication,
                                               @RequestParam(defaultValue = "30") Integer days) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(checkInService.getStudyStats(userId, days));
    }
}
