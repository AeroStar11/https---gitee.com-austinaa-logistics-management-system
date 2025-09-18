package com.example.logisticssystem.dto;
import lombok.Data;

@Data
// 定义接收自然语言的DTO
public class ParseTextRequest {
    private String text;
    // getter and setter
}