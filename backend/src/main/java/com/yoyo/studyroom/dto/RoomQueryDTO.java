package com.yoyo.studyroom.dto;

import lombok.Data;

@Data
public class RoomQueryDTO {

    private String campus;

    private String building;

    private Integer dayOfWeek;

    private Integer section;

    private Integer week;

    private Boolean hasAc;

    private Boolean hasPower;

    private Boolean hasWifi;

    private Boolean hasQuietZone;
}
