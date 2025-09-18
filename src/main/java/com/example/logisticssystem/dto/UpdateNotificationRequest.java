package com.example.logisticssystem.dto;

import lombok.Data;

import jakarta.validation.constraints.Size;

@Data
public class UpdateNotificationRequest {
    
    @Size(max = 65535, message = "标题长度不能超过65535个字符")
    private String title;

    @Size(max = Integer.MAX_VALUE, message = "内容长度不能超过最大值")
    private String content;
}
