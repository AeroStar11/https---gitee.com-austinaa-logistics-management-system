package com.example.logisticssystem.controller;

import com.example.logisticssystem.dto.ApiResponse;
import com.example.logisticssystem.entity.Address;
import com.example.logisticssystem.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address") // 建议使用复数形式 "addresses"
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 获取当前用户的所有地址
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Address>>> getMyAddresses() {
        List<Address> addresses = addressService.getMyAddresses();
        return ResponseEntity.ok(ApiResponse.success("获取地址列表成功", addresses));
    }

    /**
     * 创建一个新地址
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Address>> createAddress(@RequestBody Address address) {
        Address newAddress = addressService.createAddress(address);
        return ResponseEntity.ok(ApiResponse.success("地址创建成功", newAddress));
    }

    /**
     * 获取指定ID的地址
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Address>> getAddressById(@PathVariable Long id) {
        Address address = addressService.getAddressById(id);
        return ResponseEntity.ok(ApiResponse.success("获取地址成功", address));
    }

    /**
     * 修改指定ID的地址
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Address>> updateAddress(@PathVariable Long id, @RequestBody Address addressDetails) {
        Address updatedAddress = addressService.updateAddress(id, addressDetails);
        return ResponseEntity.ok(ApiResponse.success("地址更新成功", updatedAddress));
    }

    /**
     * 删除指定ID的地址
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        // 对于删除操作，data部分可以为null，所以用ApiResponse<Void>
        return ResponseEntity.ok(ApiResponse.success("地址删除成功", null));
    }
}