package com.example.logisticssystem.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreateAddressRequest {
    private String province;
    private String city;
    private String county;

    @JsonProperty("detail_addr")
    private String detailAddr;
    private String conName;
    private String conPhone;
}
