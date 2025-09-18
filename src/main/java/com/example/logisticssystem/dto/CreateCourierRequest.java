package com.example.logisticssystem.dto;

import lombok.Data;

@Data
public class CreateCourierRequest {
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String recipientName;
    private String recipientPhone;
    private String recipientAddress;
    private String itemDescription;
}