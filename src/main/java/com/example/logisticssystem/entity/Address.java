package com.example.logisticssystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 存储用户ID
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "province", nullable = false, length = 50)
    private String province;

    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Column(name = "county", nullable = false, length = 50)
    private String county;

    @Column(name = "detail_addr", nullable = false, length = 50)
    private String detailAddr;

    @Column(name = "con_name", nullable = false, length = 50)
    private String conName;

    @Column(name = "con_phone", nullable = false, length = 20)
    private String conPhone;

    @CreationTimestamp
    @Column(name = "create_at")
    private LocalDateTime createAt;

    @UpdateTimestamp
    @Column(name = "update_at")
    private LocalDateTime updateAt;
}
