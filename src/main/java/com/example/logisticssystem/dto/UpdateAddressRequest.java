package com.example.logisticssystem.dto;

import lombok.Data;

@Data
public class UpdateAddressRequest {
    private String province;
    private String city;
    private String county;
    private String detailAddr;
    private String conName;
    private String conPhone;
}
