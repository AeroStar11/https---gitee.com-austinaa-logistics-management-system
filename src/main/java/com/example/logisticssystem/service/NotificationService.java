package com.example.logisticssystem.service;

import com.example.logisticssystem.dto.CreateNotificationRequest;
import com.example.logisticssystem.dto.NotificationResponse;
import com.example.logisticssystem.dto.UpdateNotificationRequest;
import com.example.logisticssystem.entity.Notification;
import com.example.logisticssystem.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * 创建新通知
     */
    public NotificationResponse createNotification(CreateNotificationRequest request) {
        Notification notification = new Notification();
        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());

        Notification savedNotification = notificationRepository.save(notification);
        return convertToResponse(savedNotification);
    }

    /**
     * 根据ID获取通知
     */
    public NotificationResponse getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知未找到, ID: " + id));
        return convertToResponse(notification);
    }

    /**
     * 获取所有通知
     */
    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 更新通知
     */
    public NotificationResponse updateNotification(Long id, UpdateNotificationRequest request) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知未找到, ID: " + id));

        if (request.getTitle() != null) {
            notification.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            notification.setContent(request.getContent());
        }

        Notification updatedNotification = notificationRepository.save(notification);
        return convertToResponse(updatedNotification);
    }

    /**
     * 删除通知
     */
    public void deleteNotification(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("通知未找到, ID: " + id);
        }
        notificationRepository.deleteById(id);
    }

    /**
     * 根据标题搜索通知
     */
    public List<NotificationResponse> searchNotificationsByTitle(String title) {
        return notificationRepository.findByTitleContaining(title)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据内容搜索通知
     */
    public List<NotificationResponse> searchNotificationsByContent(String content) {
        return notificationRepository.findByContentContaining(content)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据关键词搜索通知
     */
    public List<NotificationResponse> searchNotificationsByKeyword(String keyword) {
        return notificationRepository.searchByKeyword(keyword)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 根据时间范围查找通知
     */
    public List<NotificationResponse> getNotificationsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return notificationRepository.findByCreatedAtBetween(startDate, endDate)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 将Notification实体转换为NotificationResponse DTO
     */
    private NotificationResponse convertToResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getContent(),
                notification.getCreatedAt(),
                notification.getUpdatedAt()
        );
    }
}
