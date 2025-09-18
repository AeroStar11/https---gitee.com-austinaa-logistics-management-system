package com.example.logisticssystem.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GeocodingService {

    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);
    private final WebClient webClient;

    @Value("${app.amap.key}")
    private String amapKey;

    // 使用构造函数注入WebClient.Builder，这是推荐的做法
    public GeocodingService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://restapi.amap.com/v3/geocode").build();
    }

    // 定义一个简单的坐标DTO (如果你还没定义的话)
    public record Coordinates(Double longitude, Double latitude) {}

    /**
     * 将地址通过高德地图API转换为经纬度坐标
     * @param address 需要转换的地址字符串
     * @return 包含经纬度的Coordinates对象，如果失败则返回null
     */
    public Coordinates getCoordinates(String address) {
        if (address == null || address.isBlank()) {
            return null;
        }

        logger.info("正在为地址进行地理编码: {}", address);

        try {
            // 使用WebClient发起异步GET请求
            Mono<JsonNode> responseMono = this.webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/geo")
                            .queryParam("address", address)
                            .queryParam("key", this.amapKey)
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class);

            // 阻塞并等待响应结果。在Service层，对于这种单个、必要的调用，阻塞是可接受的。
            JsonNode responseNode = responseMono.block();

            // --- 解析返回的JSON ---
            if (responseNode != null && "1".equals(responseNode.get("status").asText()) && "OK".equals(responseNode.get("info").asText())) {
                JsonNode geocodes = responseNode.get("geocodes");
                if (geocodes.isArray() && !geocodes.isEmpty()) {
                    // 获取第一个地理编码结果
                    JsonNode locationNode = geocodes.get(0).get("location");
                    String location = locationNode.asText(); // "经度,纬度" 格式的字符串

                    String[] coords = location.split(",");
                    if (coords.length == 2) {
                        double longitude = Double.parseDouble(coords[0]);
                        double latitude = Double.parseDouble(coords[1]);
                        Coordinates result = new Coordinates(longitude, latitude);
                        logger.info("地址 '{}' 的地理编码结果: {}", address, result);
                        return result;
                    }
                }
            }
            // 如果API返回失败或没有结果，记录日志
            logger.warn("地理编码失败，地址: '{}', 高德API响应: {}", address, responseNode != null ? responseNode.toString() : "无响应");
            return null;

        } catch (Exception e) {
            logger.error("调用高德地理编码API时发生异常, 地址: {}", address, e);
            return null;
        }
    }
}