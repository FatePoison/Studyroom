package com.yoyo.studyroom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("room_schedule")
public class RoomSchedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roomId;

    private Integer dayOfWeek;

    private Integer startSection;

    private Integer endSection;

    private Integer startWeek;

    private Integer endWeek;

    private String courseName;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
