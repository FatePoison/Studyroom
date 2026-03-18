package com.yoyo.studyroom.dto;

import lombok.Data;

@Data
public class UserPreferenceDTO {

    private Boolean preferQuiet;

    private Boolean preferAc;

    private Boolean preferPower;

    private Integer maxDistance;
}
