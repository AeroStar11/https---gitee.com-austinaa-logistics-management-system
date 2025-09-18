package com.example.logisticssystem.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@DependsOn("milvusService")
public class KnowledgeBaseService {
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseService.class);

    @Autowired private ResourceLoader resourceLoader;
    @Autowired private EmbeddingService embeddingService;
    @Autowired private MilvusService milvusService;

    @PostConstruct
    public void initializeKnowledgeBase() {
//        logger.info("正在检查知识库是否需要初始化...");
//
//        try {
//            // --- 核心修改：检查Collection是否为空 ---
//            long entityCount = milvusService.getKnowledgeBaseEntityCount();
//            if (entityCount > 0) {
//                logger.info("知识库Collection不为空（包含 {} 条数据），跳过初始化。", entityCount);
//                return; // 直接返回，不执行后续操作
//            }
//
//            logger.info("知识库为空，开始执行初始化...");
//            // ... 原来的读取文件、向量化、插入的逻辑 ...
//            Resource resource = resourceLoader.getResource("classpath:knowledge_base.txt");
//            String content = resource.getContentAsString(StandardCharsets.UTF_8);
//            String[] chunks = content.split("---");
//
//            for (String chunk : chunks) {
//                if (chunk != null && !chunk.trim().isEmpty()) {
//                    List<Float> vector = embeddingService.getEmbedding(chunk.trim());
//                    milvusService.insertKnowledgeChunk(chunk.trim(), vector);
//                }
//            }
//            logger.info("知识库初始化完成！");
//
//        } catch (Exception e) {
//            logger.error("知识库初始化失败！", e);
//        }
    }
}