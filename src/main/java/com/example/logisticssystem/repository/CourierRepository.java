package com.example.logisticssystem.repository;
import com.example.logisticssystem.entity.Courier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.logisticssystem.entity.User;
import java.util.List;

public interface CourierRepository extends JpaRepository<Courier, Long> {
    Optional<Courier> findByTrackingNumber(String trackingNumber);

    // --- 核心修改：根据 userId (Long类型) 查找 ---
    List<Courier> findByUserId(Long userId);
    // 新增：根据用户ID和收件人姓名，查找最近的一条订单
    Optional<Courier> findTopByUserIdAndRecipientNameOrderByCreatedAtDesc(Long userId, String recipientName);
    // --- 新增：根据用户ID查找最近的一条订单 ---
    Optional<Courier> findTopByUserIdOrderByCreatedAtDesc(Long userId);

}