package com.example.logisticssystem.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LLMService {
    // 使用 SLF4J 进行日志记录
    private static final Logger logger = LoggerFactory.getLogger(LLMService.class);

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper(); // 创建一个可复用的ObjectMapper实例

    @Value("${app.zhipu.api-key}")
    private String apiKey;

    public LLMService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://open.bigmodel.cn/api/paas/v4").build();
    }

    public String chat(String userQuestion, List<String> context) {
        // 1. 构建背景知识字符串
        String contextString = context.stream()
                .collect(Collectors.joining("\n---\n"));

        // 2. 构建精密的Prompt
        String prompt = String.format(
                "你是一个专业的物流客服，请根据下面提供的背景知识来回答用户的问题。回答要友好、简洁、准确，并且只使用背景知识中的信息，不要自己编造内容。\n\n" +
                        "【背景知识】:\n%s\n\n" +
                        "【用户问题】:\n%s",
                contextString,
                userQuestion
        );

        // 3. 构建请求体 (参考智谱API文档的格式)
        Map<String, Object> requestBody = Map.of(
                "model", "glm-3-turbo",
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        // 4. 发送请求并获取回答
        try {
            JsonNode response = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            // 解析返回的JSON，获取最终答案
            return response.get("choices").get(0).get("message").get("content").asText();
        } catch (Exception e) {
            return "抱歉，我现在遇到了一些问题，无法回答您。请稍后再试。";
        }
    }


    public Map<String, String> extractCourierInfo(String text) {
        // 1. 定义我们期望的“工具/函数”的结构，这其实就是我们的JSON Schema
        Map<String, Object> functionTool = Map.of(
                "type", "function",
                "function", Map.of(
                        "name", "extract_courier_details",
                        "description", "从用户文本中提取快递订单的详细信息",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "senderName", Map.of("type", "string", "description", "寄件人姓名"),
                                        "recipientName", Map.of("type", "string", "description", "收件人姓名"),
                                        "itemDescription", Map.of("type", "string", "description", "物品的详细描述"),
                                        "senderAddress", Map.of("type", "string", "description", "寄件人地址"),
                                        "recipientAddress", Map.of("type", "string", "description", "收件人地址")
                                ),
                                "required", List.of("recipientName", "itemDescription") // 可以指定哪些是必须的
                        )
                )
        );

        // 2. 构建请求体，包含 tools 和 tool_choice
        Map<String, Object> requestBody = Map.of(
                "model", "glm-4", // GLM-4对工具调用的支持更好
                "messages", List.of(Map.of("role", "user", "content", text)),
                "tools", List.of(functionTool),
                "tool_choice", "auto" // 让模型自动决定是否调用工具
        );

        try {
            JsonNode responseNode = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (responseNode != null && responseNode.has("choices")) {
                JsonNode choices = responseNode.get("choices");
                if (choices.isArray() && !choices.isEmpty()) {
                    JsonNode toolCalls = choices.get(0).get("message").get("tool_calls");
                    if (toolCalls != null && toolCalls.isArray() && !toolCalls.isEmpty()) {
                        String argumentsJson = toolCalls.get(0).get("function").get("arguments").asText();

                        // --- 日志记录修复 ---
                        logger.info("LLM提取出的JSON: {}", argumentsJson);

                        return objectMapper.readValue(argumentsJson, new TypeReference<>() {});
                    }
                }
            }
            // --- 日志记录修复 ---
            logger.warn("LLM未能按预期进行工具调用。用户输入: {}", text);
            return Collections.emptyMap();

        } catch (Exception e) {
            // --- 日志记录修复 ---
            logger.error("调用LLM进行信息提取时发生异常, 用户输入: {}", text, e);
            return Collections.emptyMap();
        }
    }
}