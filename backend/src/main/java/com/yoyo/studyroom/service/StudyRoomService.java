package com.yoyo.studyroom.service;

import com.yoyo.studyroom.dto.RecommendRequest;
import com.yoyo.studyroom.dto.RecommendResultVO;
import com.yoyo.studyroom.dto.RoomQueryDTO;
import com.yoyo.studyroom.dto.RoomRecommendVO;
import com.yoyo.studyroom.entity.RoomSchedule;
import com.yoyo.studyroom.entity.StudyRoom;

import java.util.List;
import java.util.Map;

public interface StudyRoomService {

    /**
     * 查询所有自习室
     */
    List<StudyRoom> getAllRooms();

    /**
     * 查询自习室详情
     */
    StudyRoom getRoomDetail(Long roomId);

    /**
     * 查询空闲教室
     */
    List<StudyRoom> getAvailableRooms(RoomQueryDTO queryDTO);

    /**
     * 智能推荐自习室（含天气信息）
     */
    RecommendResultVO recommendRooms(Long userId, RecommendRequest request);

    /**
     * 获取教室排课信息
     */
    List<RoomSchedule> getRoomSchedule(Long roomId, Integer dayOfWeek);

    /**
     * 获取自习室使用率统计
     */
    List<Map<String, Object>> getRoomUsageStats();
}
