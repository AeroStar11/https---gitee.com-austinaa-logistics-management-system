package com.example.logisticssystem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private final WebClient webClient;

    // 智谱AI的API Key
    @Value("${app.zhipu.api-key}")
    private String apiKey;

    public EmbeddingService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://open.bigmodel.cn/api/paas/v4").build();
    }

    /**
     * 将文本通过智谱AI模型转换为向量
     * @param text 需要转换的文本
     * @return 包含浮点数的向量列表，如果失败则返回空列表
     */
    public List<Float> getEmbedding(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        // 构建请求体
        Map<String, String> requestBody = Map.of(
                "model", "embedding-2",
                "input", text
        );

        try {
            // 发起异步请求，并将响应体转换为 JsonNode
            JsonNode responseNode = webClient.post()
                    .uri("/embeddings")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block(); // 在服务端阻塞等待结果，对于Service层是可行的

            // --- 正确地解析JSON ---
            if (responseNode != null && responseNode.has("data")) {
                JsonNode dataArray = responseNode.get("data");
                if (dataArray.isArray() && !dataArray.isEmpty()) {
                    // 获取data数组的第一个元素
                    JsonNode firstElement = dataArray.get(0);
                    if (firstElement.has("embedding")) {
                        JsonNode embeddingNode = firstElement.get("embedding");
                        if (embeddingNode.isArray()) {
                            // 遍历 embedding 数组，将每个元素转换为 Float
                            List<Float> vector = new ArrayList<>();
                            for (JsonNode floatNode : embeddingNode) {
                                vector.add(floatNode.floatValue());
                            }
                            return vector;
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 在实际项目中，这里应该使用日志库记录错误
            System.err.println("调用Embedding API失败: " + e.getMessage());
            // 可以在这里抛出自定义异常
        }

        // 如果任何一步解析失败，都返回一个空列表
        return Collections.emptyList();
    }
}