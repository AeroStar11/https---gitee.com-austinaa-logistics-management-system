package com.example.logisticssystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {
    private Long id;
    private Long employeeId;
    private String trackingNumber;  // 改成 trackingNumber
    private LocalDateTime assignedAt;

    private String employeeUsername;
    private String courierTrackingNumber;
    private String courierStatus;
}
