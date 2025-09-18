package com.example.logisticssystem.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "issuerecord")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 外键关联 couriers 表的 tracking_number 字段
    @Column(name = "tracking_number", nullable = false, length = 50)
    private String trackingNumber;

    @Column(name = "type", nullable = false, length = 50)
    private String type; // 待处理类型：申请撤销或申请修改

    @Column(name = "disposition", nullable = false)
    private Long disposition; // 处理结果：0待处理，1为通过，2为不通过

    @Column(name = "disposed_at")
    private LocalDateTime disposedAt; // 处理时间，可空

    @Column(name = "note", columnDefinition = "TEXT")
    private String note; // 管理员处理理由

    @Column(name = "chang_name", nullable = false, length = 50)
    private String changName; // 修改后的收件人

    @Column(name = "chang_phone", nullable = false, length = 50)
    private String changPhone; // 修改后的收件人联系电话

    @Column(name = "chang_address", nullable = false, length = 50)
    private String changAddress; // 修改后的收件人地址
}