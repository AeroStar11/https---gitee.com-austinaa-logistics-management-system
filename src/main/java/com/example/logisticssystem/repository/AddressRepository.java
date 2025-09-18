package com.example.logisticssystem.repository;

import com.example.logisticssystem.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    // Spring Data JPA会根据方法名自动生成查询
    // 查找某个用户的所有地址
    List<Address> findByUserId(Long userId);
}