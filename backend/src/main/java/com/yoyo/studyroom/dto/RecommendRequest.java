package com.yoyo.studyroom.dto;

import lombok.Data;

@Data
public class RecommendRequest {

    private Double latitude;    // 用户当前纬度

    private Double longitude;   // 用户当前经度

    private Integer dayOfWeek;  // 星期几

    private Integer section;    // 当前节次

    private Integer week;       // 当前周次
}
