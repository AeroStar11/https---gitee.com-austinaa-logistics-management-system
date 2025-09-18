package com.example.logisticssystem.controller;

import com.example.logisticssystem.dto.AssignmentResponse;
import com.example.logisticssystem.dto.AssignmentStatsResponse;
import com.example.logisticssystem.dto.CreateAssignmentRequest;
import com.example.logisticssystem.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    /**
     * 创建新的分配记录
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssignmentResponse> createAssignment(@Valid @RequestBody CreateAssignmentRequest request) {
        AssignmentResponse response = assignmentService.createAssignment(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID获取分配记录
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<AssignmentResponse> getAssignmentById(@PathVariable Long id) {
        AssignmentResponse response = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有分配记录
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<AssignmentResponse>> getAllAssignments() {
        List<AssignmentResponse> responses = assignmentService.getAllAssignments();
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据员工ID获取分配记录
     */
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByEmployeeId(@PathVariable Long employeeId) {
        List<AssignmentResponse> responses = assignmentService.getAssignmentsByEmployeeId(employeeId);
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据快递运单号获取分配记录
     * 之前是 courierId，现在改成 trackingNumber
     */
    @GetMapping("/courier/{trackingNumber}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByTrackingNumber(@PathVariable String trackingNumber) {
        List<AssignmentResponse> responses = assignmentService.getAssignmentsByTrackingNumber(trackingNumber);
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据时间范围获取分配记录
     */
    @GetMapping("/search/date-range")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        List<AssignmentResponse> responses = assignmentService.getAssignmentsByDateRange(start, end);
        return ResponseEntity.ok(responses);
    }

    /**
     * 获取员工在指定时间范围内的分配记录
     */
    @GetMapping("/employee/{employeeId}/date-range")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<AssignmentResponse>> getEmployeeAssignmentsByDateRange(
            @PathVariable Long employeeId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        List<AssignmentResponse> responses = assignmentService.getEmployeeAssignmentsByDateRange(employeeId, start, end);
        return ResponseEntity.ok(responses);
    }

    /**
     * 获取员工分配统计
     */
    @GetMapping("/stats/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<AssignmentStatsResponse> getEmployeeStats(@PathVariable Long employeeId) {
        AssignmentStatsResponse response = assignmentService.getEmployeeStats(employeeId);
        return ResponseEntity.ok(response);
    }

    /**
     * 删除分配记录
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok().build();
    }
}
