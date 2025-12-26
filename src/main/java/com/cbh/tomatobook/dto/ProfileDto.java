package com.cbh.tomatobook.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProfileDto {

    private Long id;
    private String username;
    private String nickname;
    private Integer gender;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String role;
}
