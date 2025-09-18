package com.example.logisticssystem.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    // ✅ 新增手机号字段
    private String phone;
}
