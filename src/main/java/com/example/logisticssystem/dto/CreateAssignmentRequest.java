package com.example.logisticssystem.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class CreateAssignmentRequest {

    @NotNull(message = "员工ID不能为空")
    private Long employeeId;

    @NotNull(message = "快递运单号不能为空")
    private String trackingNumber; // 改成 String
}
