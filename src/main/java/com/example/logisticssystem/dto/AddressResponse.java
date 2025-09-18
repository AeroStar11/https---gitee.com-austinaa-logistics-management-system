package com.example.logisticssystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private Long id;
    private String province;
    private String city;
    private String county;
    private String detailAddr;
    private String conName;
    private String conPhone;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    // 完整地址字符串（省份+城市+县区+详细地址）
    public String getFullAddress() {
        return province + city + county + detailAddr;
    }
}
