package com.example.logisticssystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class QAService {
    @Autowired private EmbeddingService embeddingService;
    @Autowired private MilvusService milvusService;
    @Autowired private LLMService llmService;

    public String answer(String question) {
        // 1. 问题向量化
        List<Float> questionVector = embeddingService.getEmbedding(question);

        // 2. 检索相关知识
        List<String> context = milvusService.searchKnowledgeBase(questionVector, 3); // 检索最相关的3条

        if (context.isEmpty()) {
            return "抱歉，我在知识库中没有找到与您问题相关的信息。";
        }

        // 3. 调用LLM生成答案
        return llmService.chat(question, context);
    }
}