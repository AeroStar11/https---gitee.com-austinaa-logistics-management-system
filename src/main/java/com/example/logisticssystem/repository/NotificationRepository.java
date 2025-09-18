package com.example.logisticssystem.repository;

import com.example.logisticssystem.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * 根据标题查找通知
     */
    List<Notification> findByTitleContaining(String title);

    /**
     * 根据内容查找通知
     */
    List<Notification> findByContentContaining(String content);

    /**
     * 根据标题和内容搜索通知
     */
    @Query("SELECT n FROM Notification n WHERE " +
            "n.title LIKE %:keyword% OR " +
            "n.content LIKE %:keyword%")
    List<Notification> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 根据创建时间范围查找通知
     */
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findByCreatedAtBetween(@Param("startDate") java.time.LocalDateTime startDate, 
                                            @Param("endDate") java.time.LocalDateTime endDate);
}
