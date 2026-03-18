package com.yoyo.studyroom.controller;

import com.yoyo.studyroom.dto.RecommendRequest;
import com.yoyo.studyroom.dto.RecommendResultVO;
import com.yoyo.studyroom.dto.RoomQueryDTO;
import com.yoyo.studyroom.dto.RoomRecommendVO;
import com.yoyo.studyroom.entity.RoomSchedule;
import com.yoyo.studyroom.entity.StudyRoom;
import com.yoyo.studyroom.service.StudyRoomService;
import com.yoyo.studyroom.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class StudyRoomController {

    private final StudyRoomService studyRoomService;

    /**
     * 获取所有自习室
     */
    @GetMapping
    public Result<List<StudyRoom>> getAllRooms() {
        return Result.success(studyRoomService.getAllRooms());
    }

    /**
     * 获取自习室详情
     */
    @GetMapping("/{id}")
    public Result<StudyRoom> getRoomDetail(@PathVariable Long id) {
        return Result.success(studyRoomService.getRoomDetail(id));
    }

    /**
     * 查询空闲教室
     */
    @GetMapping("/available")
    public Result<List<StudyRoom>> getAvailableRooms(RoomQueryDTO queryDTO) {
        return Result.success(studyRoomService.getAvailableRooms(queryDTO));
    }

    /**
     * 智能推荐自习室（含天气信息）
     */
    @GetMapping("/recommend")
    public Result<RecommendResultVO> recommendRooms(Authentication authentication,
                                                     RecommendRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(studyRoomService.recommendRooms(userId, request));
    }

    /**
     * 获取教室排课信息
     */
    @GetMapping("/{id}/schedule")
    public Result<List<RoomSchedule>> getRoomSchedule(@PathVariable Long id,
                                                       @RequestParam Integer dayOfWeek) {
        return Result.success(studyRoomService.getRoomSchedule(id, dayOfWeek));
    }

    /**
     * 自习室使用率统计
     */
    @GetMapping("/usage-stats")
    public Result<List<Map<String, Object>>> getRoomUsageStats() {
        return Result.success(studyRoomService.getRoomUsageStats());
    }
}
