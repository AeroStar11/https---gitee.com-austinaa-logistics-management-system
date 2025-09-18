package com.example.logisticssystem.controller;

import java.util.HashMap;
import org.springframework.security.access.AccessDeniedException;
import com.example.logisticssystem.dto.CreateCourierRequest;
import com.example.logisticssystem.dto.UpdateStatusRequest;
import com.example.logisticssystem.dto.ParseTextRequest;
import com.example.logisticssystem.dto.ApiResponse;
import com.example.logisticssystem.entity.Courier;
import com.example.logisticssystem.service.CourierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // ✅ 必须导入 Map，否则报错

@RestController
@RequestMapping("/api/couriers")
public class CourierController {

    @Autowired
    private CourierService courierService;

    /** 创建快递 */
    @PostMapping
    public ResponseEntity<Courier> create(@RequestBody CreateCourierRequest request) {
        return ResponseEntity.ok(courierService.createCourier(request));
    }

    /** 查看当前用户的所有订单 (USER, ADMIN) */
    @GetMapping("/my-orders")
    public ResponseEntity<List<Courier>> getMyOrders() {
        return ResponseEntity.ok(courierService.getMyOrders());
    }

    /** 获取当前用户的所有订单，统一返回 ApiResponse 格式 */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Courier>>> getUserOrders() {
        try {
            List<Courier> orders = courierService.getMyOrders(); // 调用 service 获取当前用户订单
            return ResponseEntity.ok(ApiResponse.success("success", orders));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(500, "获取订单失败：" + e.getMessage()));
        }
    }

    /** 查看所有订单 (仅限ADMIN) */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Courier>> getAllCouriersForAdmin() {
        return ResponseEntity.ok(courierService.getAllCouriers());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<Object>> cancelCourier(@PathVariable Long id) {
        try {
            boolean cancelled = courierService.cancelCourier(id);

            if (cancelled) {
                // 返回空对象 {} 而不是 null
                return ResponseEntity.ok(ApiResponse.success("已申请，等待管理员处理", new HashMap<>()));
            } else {
                return ResponseEntity.ok(ApiResponse.success("订单不存在或已取消", new HashMap<>()));
            }
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(500, "取消订单失败：" + e.getMessage()));
        }
    }




    /** 修改备注 (USER, ADMIN) —— 实际上是更新 itemDescription */
    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Courier> updateRemark(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String remark = body.get("remark");
        return ResponseEntity.ok(courierService.updateRemark(id, remark));
    }

    /** 确认支付订单 */
    @PostMapping("/pay/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<Object>> payCourier(@PathVariable Long id) {
        try {
            courierService.payCourier(id);
            return ResponseEntity.ok(ApiResponse.success("支付成功", new HashMap<>()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /** 根据ID查询单个订单 */
    @GetMapping("/{id}")
    public ResponseEntity<Courier> getById(@PathVariable Long id) {
        return ResponseEntity.ok(courierService.getCourierById(id));
    }

    /** 更新状态 (仅ADMIN) */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Courier> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(courierService.updateStatus(id, request.getStatus()));
    }

    /** 语义搜索 */
    @GetMapping("/search")
    public ResponseEntity<List<Courier>> search(@RequestParam String q) {
        return ResponseEntity.ok(courierService.searchBySemantic(q));
    }

    /** AI 解析文本生成订单草稿 */
    @PostMapping("/parse-from-text")
    public ResponseEntity<CreateCourierRequest> parseFromText(@RequestBody ParseTextRequest request) {
        CreateCourierRequest draft = courierService.createDraftFromText(request.getText());
        return ResponseEntity.ok(draft);
    }
}
