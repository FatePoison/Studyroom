package com.yoyo.studyroom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("study_room")
public class StudyRoom {

    @TableId(type = IdType.AUTO)
    private Long id;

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

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
