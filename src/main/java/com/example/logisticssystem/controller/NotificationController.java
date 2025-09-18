package com.example.logisticssystem.controller;

import com.example.logisticssystem.dto.CreateNotificationRequest;
import com.example.logisticssystem.dto.NotificationResponse;
import com.example.logisticssystem.dto.UpdateNotificationRequest;
import com.example.logisticssystem.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 创建新通知
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationResponse> createNotification(@Valid @RequestBody CreateNotificationRequest request) {
        NotificationResponse response = notificationService.createNotification(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID获取通知
     */
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable Long id) {
        NotificationResponse response = notificationService.getNotificationById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有通知
     */
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
        List<NotificationResponse> responses = notificationService.getAllNotifications();
        return ResponseEntity.ok(responses);
    }

    /**
     * 更新通知
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationResponse> updateNotification(@PathVariable Long id, @Valid @RequestBody UpdateNotificationRequest request) {
        NotificationResponse response = notificationService.updateNotification(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 根据标题搜索通知
     */
    @GetMapping("/search/title")
    public ResponseEntity<List<NotificationResponse>> searchNotificationsByTitle(@RequestParam String title) {
        List<NotificationResponse> responses = notificationService.searchNotificationsByTitle(title);
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据内容搜索通知
     */
    @GetMapping("/search/content")
    public ResponseEntity<List<NotificationResponse>> searchNotificationsByContent(@RequestParam String content) {
        List<NotificationResponse> responses = notificationService.searchNotificationsByContent(content);
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据关键词搜索通知
     */
    @GetMapping("/search")
    public ResponseEntity<List<NotificationResponse>> searchNotificationsByKeyword(@RequestParam String keyword) {
        List<NotificationResponse> responses = notificationService.searchNotificationsByKeyword(keyword);
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据时间范围查找通知
     */
    @GetMapping("/search/date-range")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        List<NotificationResponse> responses = notificationService.getNotificationsByDateRange(start, end);
        return ResponseEntity.ok(responses);
    }
}
