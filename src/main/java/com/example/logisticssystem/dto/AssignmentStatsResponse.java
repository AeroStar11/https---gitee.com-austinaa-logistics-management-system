package com.example.logisticssystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentStatsResponse {
    private Long employeeId;
    private String employeeUsername;
    private Long totalAssignments;
    private Long activeAssignments;
    private Long completedAssignments;
}
