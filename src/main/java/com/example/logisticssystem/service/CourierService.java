package com.example.logisticssystem.service;

import com.example.logisticssystem.dto.CreateCourierRequest;
import com.example.logisticssystem.dto.UpdateAddressRequest;
import com.example.logisticssystem.dto.UpdateOrderAddressRequest;
import com.example.logisticssystem.entity.Courier;
import com.example.logisticssystem.entity.IssueRecord;
import com.example.logisticssystem.entity.User;
import com.example.logisticssystem.repository.CourierRepository;
import com.example.logisticssystem.repository.IssueRecordRepository;
import com.example.logisticssystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CourierService {
    @Autowired private CourierRepository courierRepository;
    @Autowired private IssueRecordRepository issueRecordRepository;
    // 在CourierService.java中
    @Autowired private EmbeddingService embeddingService;
    @Autowired private MilvusService milvusService;
    // 在CourierService.java中
    @Autowired private GeocodingService geocodingService;
    @Autowired private LLMService llmService; // 我们需要一个新的方法在LLMService中
    @Autowired private UserRepository userRepository; // 可能需要

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    @Transactional // 建议对写操作添加事务注解，保证对MySQL的操作是原子性的
    public Courier createCourier(CreateCourierRequest request) {
        // --- 新增：从SecurityContext获取当前登录的用户 ---
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        // 1. 数据转换与初始化
        Courier courier = new Courier();
        courier.setUserId(currentUser.getId());
        courier.setSenderName(request.getSenderName());
        courier.setSenderPhone(request.getSenderPhone());
        courier.setSenderAddress(request.getSenderAddress());
        courier.setRecipientName(request.getRecipientName());
        courier.setRecipientPhone(request.getRecipientPhone());
        courier.setRecipientAddress(request.getRecipientAddress());
        courier.setItemDescription(request.getItemDescription());

        // 生成唯一的运单号，并设置初始状态
        courier.setTrackingNumber(UUID.randomUUID().toString().replace("-", ""));
        courier.setStatus("已揽收");

        // 2. 地理编码
        try {
            GeocodingService.Coordinates originCoords = geocodingService.getCoordinates(request.getSenderAddress());
            GeocodingService.Coordinates destCoords = geocodingService.getCoordinates(request.getRecipientAddress());

            if (originCoords != null) {
                courier.setOriginLatitude(originCoords.latitude());
                courier.setOriginLongitude(originCoords.longitude());
            }
            if (destCoords != null) {
                courier.setDestinationLatitude(destCoords.latitude());
                courier.setDestinationLongitude(destCoords.longitude());
            }
        } catch (Exception e) {
            // 如果地理编码失败，我们只记录日志，不中断主流程，保证快递单能创建成功
            System.out.printf("地理编码失败，地址：{} 或 {}", request.getSenderAddress(), request.getRecipientAddress(), e);

        }

        // 3. 保存到主数据库 (MySQL)
        // 这是关键一步，执行完后 courier 对象会获得数据库生成的 ID
        Courier savedCourier = courierRepository.save(courier);
        System.out.printf("用户 '{}' 创建了新的快递订单, ID: {}", currentUser.getUsername(), savedCourier.getId());
        // 使用异步线程处理耗时的AI和向量数据库操作，避免阻塞API响应
        // 这种方式可以显著提升用户体验
        new Thread(() -> {
            try {
                // 4. 准备语义文本
                String semanticText = buildSemanticText(savedCourier);

                // 5. 文本向量化
                List<Float> vector = embeddingService.getEmbedding(semanticText);

                if (vector != null && !vector.isEmpty()) {
                    // 6. 保存到向量数据库 (Milvus)
                    milvusService.insertVector(savedCourier.getId(), vector);
                    System.out.printf("ID为 {} 的快递向量已成功存入Milvus。", savedCourier.getId());
                } else {
                    System.out.printf("ID为 {} 的快递未能生成向量，跳过存入Milvus。", savedCourier.getId());
                }
            } catch (Exception e) {
                // 即使向量化失败，也不应影响主流程。记录严重错误，以便后续排查或补偿。
                System.out.printf("为ID为 {} 的快递进行向量化并存入Milvus时发生严重错误。", savedCourier.getId(), e);
            }
        }).start();

        // 7. 返回结果
        // 立即返回已保存到MySQL的对象，不等待向量化完成
        return savedCourier;
    }

    /**
     * 辅助方法，用于构建语义化描述文本
     * @param courier Courier实体
     * @return 拼接好的字符串
     */
    private String buildSemanticText(Courier courier) {
        return String.format("一份从%s寄往%s的快递，寄件人是%s，收件人是%s，包裹里是%s。",
                courier.getSenderAddress(),
                courier.getRecipientAddress(),
                courier.getSenderName(),
                courier.getRecipientName(),
                courier.getItemDescription());
    }
    @Transactional
    public boolean cancelCourier(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        Optional<Courier> courierOpt = courierRepository.findById(id);
        if (courierOpt.isEmpty()) {
            return false;
        }

        Courier courier = courierOpt.get();

        // 拆分角色
        Set<String> roleSet = new HashSet<>(Arrays.asList(currentUser.getRoles().split(",")));

        // 权限校验：只有管理员或订单所有者才能撤销
        if (!roleSet.contains("ROLE_ADMIN") && !courier.getUserId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("您无权撤销此订单");
        }

        // 如果订单已经处于终态，可以阻止重复取消
        if ("已取消".equals(courier.getStatus())) {
            return true; // 已经取消，直接返回成功
        }

        courier.setStatus("已取消");
        courierRepository.save(courier);

        System.out.printf("用户 '%s' 撤销了快递订单, ID: %d%n", currentUser.getUsername(), courier.getId());
        return true;
    }

    // 新增语义搜索方法
    public List<Courier> searchBySemantic(String query) {
        // 1. 获取查询语句的向量
        List<Float> queryVector = embeddingService.getEmbedding(query);

        // 2. 在Milvus中搜索相似的ID
        List<Long> similarIds = milvusService.searchTopKSimilar(queryVector, 5);

        // 3. 根据ID从MySQL中查询完整的快递信息
        if (similarIds.isEmpty()) {
            return Collections.emptyList();
        }
        return courierRepository.findAllById(similarIds);
    }

    // --- 重构 getCourierById ---
    public Courier getCourierById(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        Courier courier = courierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("快递未找到, ID: " + id));

        // 将 roles 字符串按逗号拆分成 Set
        Set<String> roleSet = new HashSet<>(Arrays.asList(currentUser.getRoles().split(",")));

        if (roleSet.contains("ROLE_ADMIN") || courier.getUserId().equals(currentUser.getId())) {
            return courier;
        } else {
            throw new org.springframework.security.access.AccessDeniedException("您无权查看此订单");
        }

    }

    public List<Courier> getAllCouriers() {
        return courierRepository.findAll();
    }

    public Courier updateStatus(Long id, String newStatus) {
        Courier courier = getCourierById(id);
        courier.setStatus(newStatus);
        return courierRepository.save(courier);
    }

    // --- 重构 getMyOrders ---
    public List<Courier> getMyOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        // 直接使用用户ID查询
        return courierRepository.findByUserId(currentUser.getId());
    }


    public CreateCourierRequest createDraftFromText(String text) {
        // 1. 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        // 2.【第一阶段】调用LLM进行信息提取
        Map<String, String> extractedInfo = llmService.extractCourierInfo(text);

        CreateCourierRequest draft = new CreateCourierRequest();
        draft.setItemDescription(extractedInfo.getOrDefault("itemDescription", ""));
        draft.setSenderName(extractedInfo.getOrDefault("senderName", ""));
        draft.setSenderAddress(extractedInfo.getOrDefault("senderAddress", ""));
        // 电话字段通常LLM难以提取，先留空
        draft.setSenderPhone("");
        draft.setRecipientName(extractedInfo.getOrDefault("recipientName", ""));
        draft.setRecipientAddress(extractedInfo.getOrDefault("recipientAddress", ""));
        draft.setRecipientPhone("");

        // 3.【第二阶段】基于上下文（收件人姓名）的用户习惯填充
        String recipientName = draft.getRecipientName();
        if (recipientName != null && !recipientName.isEmpty()) {
            Optional<Courier> latestOrderToRecipient = courierRepository
                    .findTopByUserIdAndRecipientNameOrderByCreatedAtDesc(currentUser.getId(), recipientName);

            if (latestOrderToRecipient.isPresent()) {
                Courier history = latestOrderToRecipient.get();
                // 只有当LLM没有提取到地址和电话时，才用历史数据填充
                if (draft.getRecipientAddress().isEmpty()) {
                    draft.setRecipientAddress(history.getRecipientAddress());
                }
                if (draft.getRecipientPhone().isEmpty()) {
                    draft.setRecipientPhone(history.getRecipientPhone());
                }
            }
        }

        // 4.【第三阶段】通用的用户习惯填充（填充寄件人信息和检查必填项）
        Optional<Courier> latestOrderFromUser = courierRepository.findTopByUserIdOrderByCreatedAtDesc(currentUser.getId());

        if (latestOrderFromUser.isPresent()) {
            Courier history = latestOrderFromUser.get();
            // 如果LLM没有提取到寄件人信息，则使用用户最近一次订单的寄件人信息
            if (draft.getSenderName().isEmpty()) {
                draft.setSenderName(history.getSenderName());
            }
            if (draft.getSenderPhone().isEmpty()) {
                draft.setSenderPhone(history.getSenderPhone());
            }
            if (draft.getSenderAddress().isEmpty()) {
                draft.setSenderAddress(history.getSenderAddress());
            }
        } else {
            // 如果这是用户的第一单，没有任何历史记录，则用当前用户名作为默认寄件人
            if (draft.getSenderName().isEmpty()) {
                draft.setSenderName(currentUser.getUsername());
            }
        }

        // 5. 返回最终的、尽可能完整的订单草稿
        return draft;

    }

    @Transactional
    public Courier updateRemark(Long id, String remark) {
        Courier courier = getCourierById(id); // 复用权限校验逻辑
        courier.setItemDescription(remark);   // 用 itemDescription 作为备注
        return courierRepository.save(courier);
    }

    @Transactional
    public Courier payCourier(Long id) {
        Courier courier = getCourierById(id);

        if (!"待支付".equals(courier.getStatus())) {
            throw new RuntimeException("订单状态不允许支付");
        }

        courier.setStatus("已支付");
        return courierRepository.save(courier);
    }


    /**
     * 用户为指定ID的订单提交撤销申请
     * @param courierId 订单的数据库主键ID
     * @return 创建的问题记录
     */
    @Transactional // 确保订单状态更新和问题记录创建是原子操作
    public IssueRecord requestCancellation(Long courierId) {
        User currentUser = getCurrentUser();
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new RuntimeException("订单不存在, ID: " + courierId));

        // 权限和业务规则检查 (同之前)
        if (!courier.getUserId().equals(currentUser.getId())) {
            throw new AccessDeniedException("您无权操作此订单");
        }
        // 业务规则检查
        String currentStatus = courier.getStatus();
        if ("已完成".equals(currentStatus) || "待支付".equals(currentStatus)||"待修改".equals(currentStatus) || "待撤销".equals(currentStatus)) {
            throw new IllegalStateException("当前订单状态 '" + currentStatus + "' 不允许撤销订单");
        }
        // 1. 更新订单状态
        courier.setStatus("待撤销");
        courierRepository.save(courier);

        // 2. 创建 IssueRecord
        IssueRecord issue = new IssueRecord();
        issue.setTrackingNumber(courier.getTrackingNumber()); // **核心：存储 trackingNumber**
        issue.setType("申请撤销");
        issue.setDisposition(0L); // 0 = 待处理 (注意是Long类型)

        // 根据你的设计，撤销时也需要暂存收件人信息
        issue.setChangName(courier.getRecipientName());
        issue.setChangPhone(courier.getRecipientPhone());
        issue.setChangAddress(courier.getRecipientAddress());

        return issueRecordRepository.save(issue);
    }

    /**
     * 用户为指定ID的订单提交地址修改申请
     * @param courierId 订单的数据库主键ID
     * @param request 包含新收件人信息的DTO
     * @return 创建的问题记录 (IssueRecord)
     */
    @Transactional
    public IssueRecord requestOrderAddressUpdate(Long courierId, UpdateOrderAddressRequest request) {
        User currentUser = getCurrentUser();
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new RuntimeException("订单不存在, ID: " + courierId));

        // 权限检查：确保用户只能修改自己的订单
        if (!courier.getUserId().equals(currentUser.getId())) {
            throw new AccessDeniedException("您无权操作此订单");
        }

        // 业务规则检查
        String currentStatus = courier.getStatus();
        if ("已完成".equals(currentStatus) || "待支付".equals(currentStatus)||"待修改".equals(currentStatus) || "待撤销".equals(currentStatus)) {
            throw new IllegalStateException("当前订单状态 '" + currentStatus + "' 不允许修改地址");
        }

        // 1. 更新订单状态为“待修改”
        courier.setStatus("待修改");
        courierRepository.save(courier);

        // 2. 创建一个 IssueRecord 来记录这次申请
        IssueRecord issue = new IssueRecord();
        issue.setTrackingNumber(courier.getTrackingNumber());
        issue.setType("申请修改"); // type: 申请修改
        issue.setDisposition(0L); // 0 = 待处理

        // 暂存用户提交的新的收件人信息
        issue.setChangName(request.getRecipientName());
        issue.setChangPhone(request.getRecipientPhone());
        issue.setChangAddress(request.getRecipientAddress());

        return issueRecordRepository.save(issue);
    }


}