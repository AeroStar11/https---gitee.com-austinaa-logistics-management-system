package com.example.logisticssystem.repository;

import com.example.logisticssystem.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    /**
     * 根据员工ID查找分配记录
     */
    List<Assignment> findByEmployeeId(Long employeeId);

    /**
     * 根据快递运单号查找分配记录
     */
    List<Assignment> findByTrackingNumber(String trackingNumber);

    /**
     * 根据员工ID和快递运单号查找分配记录
     */
    List<Assignment> findByEmployeeIdAndTrackingNumber(Long employeeId, String trackingNumber);

    /**
     * 根据分配时间范围查找分配记录
     */
    @Query("SELECT a FROM Assignment a WHERE a.assignedAt BETWEEN :startDate AND :endDate ORDER BY a.assignedAt DESC")
    List<Assignment> findByAssignedAtBetween(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);

    /**
     * 查找特定员工在指定时间范围内的分配记录
     */
    @Query("SELECT a FROM Assignment a WHERE a.employeeId = :employeeId AND a.assignedAt BETWEEN :startDate AND :endDate ORDER BY a.assignedAt DESC")
    List<Assignment> findByEmployeeIdAndAssignedAtBetween(@Param("employeeId") Long employeeId,
                                                          @Param("startDate") LocalDateTime startDate,
                                                          @Param("endDate") LocalDateTime endDate);

    /**
     * 检查员工是否已被分配到特定快递订单
     */
    boolean existsByEmployeeIdAndTrackingNumber(Long employeeId, String trackingNumber);

    /**
     * 统计员工的总分配数量
     */
    long countByEmployeeId(Long employeeId);

    /**
     * 统计快递订单的分配数量
     */
    long countByTrackingNumber(String trackingNumber);
}
