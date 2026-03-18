package com.yoyo.studyroom.dto;

import lombok.Data;

@Data
public class RoomRecommendVO {

    private Long roomId;

    private String roomName;

    private String building;

    private String campus;

    private Integer floor;

    private Integer capacity;

    private Boolean hasAc;

    private Boolean hasPower;

    private Boolean hasWifi;

    private Boolean hasQuietZone;

    private Double latitude;

    private Double longitude;

    private Double distance;        // 距离(米)

    private Double score;           // 推荐评分

    private String scoreDetail;     // 评分详情

    private Double occupancyRate;   // 占用率

    private Double timeScore;       // 时间匹配分
    private Double distanceScore;   // 距离分
    private Double weatherScore;    // 天气适配分
    private Double facilityScore;   // 设施匹配分
    private Double occupancyScore;  // 空闲率分
    private String weatherEffect;   // 天气对该教室的影响说明
}
