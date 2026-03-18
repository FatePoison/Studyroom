package com.yoyo.studyroom.dto;

import lombok.Data;

@Data
public class UserProfileDTO {

    private Long id;

    private String username;

    private String realName;

    private String studentId;

    private String email;

    private String campus;

    private String avatar;
}
