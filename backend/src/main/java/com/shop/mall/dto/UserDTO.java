package com.shop.mall.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String avatar;
    private String nickname;
    private Integer gender;
    private LocalDate birthday;
    private Integer status;
    private String role;
}
