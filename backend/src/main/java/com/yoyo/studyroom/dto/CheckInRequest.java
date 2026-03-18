package com.yoyo.studyroom.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckInRequest {

    @NotNull(message = "教室ID不能为空")
    private Long roomId;
}
