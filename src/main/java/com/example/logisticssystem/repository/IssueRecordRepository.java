package com.example.logisticssystem.repository;

import com.example.logisticssystem.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    // 这个接口暂时不需要自定义方法
}