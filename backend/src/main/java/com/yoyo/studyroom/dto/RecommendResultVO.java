package com.yoyo.studyroom.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 推荐结果（包含天气信息 + 推荐列表）
 */
@Data
public class RecommendResultVO {

    /** 天气信息 */
    private Map<String, Object> weather;

    /** 天气对推荐的影响说明 */
    private String weatherAdvice;

    /** 是否为恶劣天气 */
    private Boolean badWeather;

    /** 符合偏好的推荐自习室 */
    private List<RoomRecommendVO> rooms;

    /** 不完全符合偏好的其他自习室 */
    private List<RoomRecommendVO> otherRooms;

    /** 用户偏好摘要（展示给前端） */
    private String preferenceSummary;
}
