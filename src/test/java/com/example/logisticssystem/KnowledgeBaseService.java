package com.example.logisticssystem;

import com.example.logisticssystem.service.EmbeddingService;
import com.example.logisticssystem.service.MilvusService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class KnowledgeBaseService {
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseService.class);

    @Autowired private ResourceLoader resourceLoader;
    @Autowired private EmbeddingService embeddingService;
    @Autowired private MilvusService milvusService;

    @PostConstruct // 应用启动时执行
    public void initializeKnowledgeBase() {
        logger.info("正在初始化知识库...");
        try {
            // 1. 读取文件
            Resource resource = resourceLoader.getResource("classpath:knowledge_base.txt");
            String content = resource.getContentAsString(StandardCharsets.UTF_8);

            // 2. 切分文档
            String[] chunks = content.split("---");

            for (String chunk : chunks) {
                if (chunk != null && !chunk.trim().isEmpty()) {
                    // 3. 向量化
                    List<Float> vector = embeddingService.getEmbedding(chunk.trim());
                    // 4. 存入Milvus
                    milvusService.insertKnowledgeChunk(chunk.trim(), vector);
                    logger.info("一条知识已存入Milvus。");
                }
            }
            logger.info("知识库初始化完成！");
        } catch (Exception e) {
            logger.error("知识库初始化失败！", e);
        }
    }
}