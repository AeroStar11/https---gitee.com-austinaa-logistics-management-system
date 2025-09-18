package com.example.logisticssystem.controller;

import com.example.logisticssystem.dto.ApiResponse;
import com.example.logisticssystem.dto.UpdateOrderAddressRequest; // 引入新的DTO
import com.example.logisticssystem.entity.IssueRecord;
import com.example.logisticssystem.service.CourierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/issue") // 使用你指定的路径 /api/issue
public class IssueController {

    @Autowired
    private CourierService courierService;

    /**
     * 用户为指定ID的订单提交地址修改申请
     * 对应接口 WL-01-11
     */
    @PostMapping("/change/{courierId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<IssueRecord>> submitAddressChangeRequest(
            @PathVariable Long courierId,
            @RequestBody UpdateOrderAddressRequest request) {
        try {
            IssueRecord issueRecord = courierService.requestOrderAddressUpdate(courierId, request);
            return ResponseEntity.ok(ApiResponse.success("地址修改申请已提交，等待管理员审核", issueRecord));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * 用户为指定ID的订单提交撤销申请
     */
    @PostMapping("/cancel/{courierId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<IssueRecord>> submitCancellationRequest(@PathVariable Long courierId) {
        System.out.println("D:/Users/32525/Desktop/Maven/apache-maven-:"+courierId);
        IssueRecord issueRecord = courierService.requestCancellation(courierId);
        return ResponseEntity.ok(ApiResponse.success("撤销申请已提交，等待管理员审核", issueRecord));
    }

    // TODO: 管理员审核接口
    // PUT /api/issue/approve/{issueId}
    // PUT /api/issue/reject/{issueId}
}