package com.example.logisticssystem.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class CreateNotificationRequest {
    
    @Size(max = 65535, message = "标题长度不能超过65535个字符")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    @Size(max = Integer.MAX_VALUE, message = "内容长度不能超过最大值")
    private String content;
}
