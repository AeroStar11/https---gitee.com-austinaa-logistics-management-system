package com.example.logisticssystem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UpdateOrderAddressRequest {

    // 使用 @JsonProperty 来精确匹配前端发来的蛇形命名(snake_case)
    @JsonProperty("recipient_name")
    private String recipientName;

    @JsonProperty("recipient_phone")
    private String recipientPhone;

    @JsonProperty("recipient_address")
    private String recipientAddress;
}