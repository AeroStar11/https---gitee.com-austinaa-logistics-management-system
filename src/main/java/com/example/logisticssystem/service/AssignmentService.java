package com.example.logisticssystem.service;

import com.example.logisticssystem.dto.AssignmentResponse;
import com.example.logisticssystem.dto.AssignmentStatsResponse;
import com.example.logisticssystem.dto.CreateAssignmentRequest;
import com.example.logisticssystem.entity.Assignment;
import com.example.logisticssystem.entity.Courier;
import com.example.logisticssystem.entity.User;
import com.example.logisticssystem.repository.AssignmentRepository;
import com.example.logisticssystem.repository.CourierRepository;
import com.example.logisticssystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AssignmentService {

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourierRepository courierRepository;

    /**
     * 创建新的分配记录
     */
    public AssignmentResponse createAssignment(CreateAssignmentRequest request) {
        // 检查员工是否存在
        if (!userRepository.existsById(request.getEmployeeId())) {
            throw new RuntimeException("员工未找到, ID: " + request.getEmployeeId());
        }

        // 检查快递订单是否存在 (改成 trackingNumber)
        Courier courier = courierRepository.findByTrackingNumber(request.getTrackingNumber())
                .orElseThrow(() -> new RuntimeException("快递订单未找到, 运单号: " + request.getTrackingNumber()));

        // 检查是否已经分配过
        if (assignmentRepository.existsByEmployeeIdAndTrackingNumber(request.getEmployeeId(), request.getTrackingNumber())) {
            throw new RuntimeException("该员工已经分配到此快递订单");
        }

        Assignment assignment = new Assignment();
        assignment.setEmployeeId(request.getEmployeeId());
        assignment.setTrackingNumber(request.getTrackingNumber());

        Assignment savedAssignment = assignmentRepository.save(assignment);
        return convertToResponse(savedAssignment);
    }

    /**
     * 根据ID获取分配记录
     */
    public AssignmentResponse getAssignmentById(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分配记录未找到, ID: " + id));
        return convertToResponse(assignment);
    }

    /**
     * 获取所有分配记录
     */
    public List<AssignmentResponse> getAllAssignments() {
        return assignmentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据员工ID获取分配记录
     */
    public List<AssignmentResponse> getAssignmentsByEmployeeId(Long employeeId) {
        return assignmentRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据快递运单号获取分配记录
     */
    public List<AssignmentResponse> getAssignmentsByTrackingNumber(String trackingNumber) {
        return assignmentRepository.findByTrackingNumber(trackingNumber)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据时间范围获取分配记录
     */
    public List<AssignmentResponse> getAssignmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return assignmentRepository.findByAssignedAtBetween(startDate, endDate)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取员工在指定时间范围内的分配记录
     */
    public List<AssignmentResponse> getEmployeeAssignmentsByDateRange(Long employeeId, LocalDateTime startDate, LocalDateTime endDate) {
        return assignmentRepository.findByEmployeeIdAndAssignedAtBetween(employeeId, startDate, endDate)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 删除分配记录
     */
    public void deleteAssignment(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new RuntimeException("分配记录未找到, ID: " + id);
        }
        assignmentRepository.deleteById(id);
    }

    /**
     * 获取员工分配统计
     */
    public AssignmentStatsResponse getEmployeeStats(Long employeeId) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("员工未找到, ID: " + employeeId));

        long totalAssignments = assignmentRepository.countByEmployeeId(employeeId);

        // 获取该员工的所有分配记录，统计不同状态的订单数量
        List<Assignment> assignments = assignmentRepository.findByEmployeeId(employeeId);

        long activeAssignments = assignments.stream()
                .map(Assignment::getTrackingNumber)
                .map(trackingNumber -> courierRepository.findByTrackingNumber(trackingNumber).orElse(null))
                .filter(courier -> courier != null && !"已完成".equals(courier.getStatus()) && !"已取消".equals(courier.getStatus()))
                .count();

        long completedAssignments = assignments.stream()
                .map(Assignment::getTrackingNumber)
                .map(trackingNumber -> courierRepository.findByTrackingNumber(trackingNumber).orElse(null))
                .filter(courier -> courier != null && "已完成".equals(courier.getStatus()))
                .count();

        return new AssignmentStatsResponse(
                employeeId,
                employee.getUsername(),
                totalAssignments,
                activeAssignments,
                completedAssignments
        );
    }

    /**
     * 将Assignment实体转换为AssignmentResponse DTO
     */
    private AssignmentResponse convertToResponse(Assignment assignment) {
        AssignmentResponse response = new AssignmentResponse();
        response.setId(assignment.getId());
        response.setEmployeeId(assignment.getEmployeeId());
        response.setTrackingNumber(assignment.getTrackingNumber());
        response.setAssignedAt(assignment.getAssignedAt());

        // 获取员工用户名
        User employee = userRepository.findById(assignment.getEmployeeId()).orElse(null);
        if (employee != null) {
            response.setEmployeeUsername(employee.getUsername());
        }

        // 获取快递订单信息
        Courier courier = courierRepository.findByTrackingNumber(assignment.getTrackingNumber()).orElse(null);
        if (courier != null) {
            response.setCourierTrackingNumber(courier.getTrackingNumber());
            response.setCourierStatus(courier.getStatus());
        }

        return response;
    }
}
