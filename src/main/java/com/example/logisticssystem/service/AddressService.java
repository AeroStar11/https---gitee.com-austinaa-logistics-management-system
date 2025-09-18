package com.example.logisticssystem.service;

import com.example.logisticssystem.entity.Address;
import com.example.logisticssystem.entity.User;
import com.example.logisticssystem.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    // 创建新地址
    public Address createAddress(Address addressFromRequest) {
        // 使用一个新的变量名，避免混淆
        Address addressToSave = addressFromRequest;

        try {
            System.out.printf("Service: 开始处理创建地址请求...");
            System.out.printf("Service: 接收到的前端数据: {}", addressToSave.toString());

            User currentUser = getCurrentUser();
            if (currentUser == null || currentUser.getId() == null) {
                String errorMsg = "Service: 严重错误 - 无法获取当前登录用户信息或用户ID！";
                System.out.printf(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            Long currentUserId = currentUser.getId();
            System.out.printf("Service: 当前登录用户ID为: {}", currentUserId);

            addressToSave.setUserId(currentUserId);
            System.out.printf("Service: 准备保存到数据库的完整地址实体: {}", addressToSave.toString());

            Address savedAddress = addressRepository.save(addressToSave);
            System.out.printf("Service: 地址保存成功！ID为: {}", savedAddress.getId());

            return savedAddress;

        } catch (Exception e) {
            // 这是最关键的一行日志！
            System.out.printf("Service: 在执行 addressRepository.save() 时捕获到异常！", e);

            // 重新抛出，以便全局异常处理器能捕获它
            throw new RuntimeException("创建地址时数据库操作失败", e);
        }
    }



    // 获取当前用户的所有地址
    public List<Address> getMyAddresses() {
        User currentUser = getCurrentUser();
        return addressRepository.findByUserId(currentUser.getId());
    }

    // 获取指定ID的地址 (带权限检查)
    public Address getAddressById(Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("地址未找到, ID: " + id));

        // 权限检查：确保用户只能获取自己的地址
        if (!address.getUserId().equals(getCurrentUser().getId())) {
            throw new AccessDeniedException("您无权访问此地址");
        }
        return address;
    }

    // 修改地址
    public Address updateAddress(Long id, Address updatedAddressDetails) {
        // 先获取并校验地址的所有权
        Address existingAddress = getAddressById(id);

        // 更新允许修改的字段
        existingAddress.setProvince(updatedAddressDetails.getProvince());
        existingAddress.setCity(updatedAddressDetails.getCity());
        existingAddress.setCounty(updatedAddressDetails.getCounty());
        existingAddress.setDetailAddr(updatedAddressDetails.getDetailAddr());
        existingAddress.setConName(updatedAddressDetails.getConName());
        existingAddress.setConPhone(updatedAddressDetails.getConPhone());

        return addressRepository.save(existingAddress);
    }

    // 删除地址
    public void deleteAddress(Long id) {
        // 先获取并校验地址的所有权
        Address addressToDelete = getAddressById(id);
        addressRepository.delete(addressToDelete);
    }
}