package com.yoyo.studyroom.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseDTO {

    private Long id;

    @NotBlank(message = "课程名称不能为空")
    private String courseName;

    private String teacher;

    private String location;

    @NotNull(message = "星期几不能为空")
    @Min(value = 1, message = "星期几范围1-7")
    @Max(value = 7, message = "星期几范围1-7")
    private Integer dayOfWeek;

    @NotNull(message = "开始节次不能为空")
    @Min(value = 1, message = "节次最小为1")
    private Integer startSection;

    @NotNull(message = "结束节次不能为空")
    private Integer endSection;

    @Min(value = 1, message = "周次最小为1")
    private Integer startWeek;

    @Max(value = 20, message = "周次最大为20")
    private Integer endWeek;

    private String color;
}
