package com.example.logisticssystem.service;
// (省略import)
import io.milvus.client.MilvusServiceClient;
import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.grpc.*;
import io.milvus.param.*;
import io.milvus.param.collection.*;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.param.index.CreateIndexParam;
import io.milvus.response.SearchResultsWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class MilvusService {
    @Autowired private MilvusServiceClient milvusClient;
    public static final String COLLECTION_NAME = "logistics_collection";
    public static final String ID_FIELD = "courier_id";
    public static final String VECTOR_FIELD = "description_vector";
    // 假设你的模型是 embedding-2
    public static final int VECTOR_DIM = 1024;
    // --- 新增：知识库Collection常量 ---
    public static final String KB_COLLECTION_NAME = "knowledge_base_collection";
    public static final String KB_ID_FIELD = "chunk_id";
    public static final String KB_CONTENT_FIELD = "chunk_content";
    public static final String KB_VECTOR_FIELD = "content_vector";

    @PostConstruct
    public void init() {
//        // 初始化快递Collection
//        initCourierCollection();
//
//        // --- 新增：初始化知识库Collection ---
//        initKnowledgeBaseCollection();
    }

    public void initCourierCollection() {
        // ... 创建Collection的逻辑 ...
        // (省略，假设这部分是正确的)

        // --- 新增：创建索引并加载Collection ---
        // 1. 为向量字段创建索引 (这是高效搜索的前提)
        System.out.printf("正在为 Milvus Collection '{}' 的字段 '{}' 创建索引...", COLLECTION_NAME, VECTOR_FIELD);
        milvusClient.createIndex(
                CreateIndexParam.newBuilder()
                        .withCollectionName(COLLECTION_NAME)
                        .withFieldName(VECTOR_FIELD)
                        .withIndexType(IndexType.IVF_FLAT) // 选择一种索引类型，IVF_FLAT是常用的一种
                        .withMetricType(MetricType.L2) // 必须与搜索时使用的度量方式一致
                        .withExtraParam("{\"nlist\":1024}") // 索引参数
                        .build()
        );
        System.out.printf("索引创建成功。");

        // 2. 将Collection加载到内存
        System.out.printf("正在将 Milvus Collection '{}' 加载到内存...", COLLECTION_NAME);
        milvusClient.loadCollection(
                LoadCollectionParam.newBuilder().withCollectionName(COLLECTION_NAME).build()
        );
        System.out.printf("Collection '{}' 加载成功。", COLLECTION_NAME);
    }


    public void insertVector(long courierId, List<Float> vector) {
        // 创建两个列表来存储字段数据
        List<Long> idList = Collections.singletonList(courierId);
        List<List<Float>> vectorList = Collections.singletonList(vector);

        // 使用通用的 withField 方法
        List<InsertParam.Field> fields = new ArrayList<>();
        fields.add(new InsertParam.Field(ID_FIELD, idList));
        fields.add(new InsertParam.Field(VECTOR_FIELD, vectorList));

        InsertParam insertParam = InsertParam.newBuilder()
                .withCollectionName(COLLECTION_NAME)
                .withFields(fields) // 使用 withFields 传入一个字段列表
                .build();

        R<MutationResult> response = milvusClient.insert(insertParam);

        // 检查插入是否成功
        if (response.getStatus() != R.Status.Success.getCode()) {
            throw new RuntimeException("Failed to insert vector into Milvus: " + response.getMessage());
        }
    }

    public List<Long> searchTopKSimilar(List<Float> queryVector, int topK) {
        // --- 关键修改：在搜索前不再需要手动加载，因为已经在启动时加载了 ---
        // milvusClient.loadCollection(LoadCollectionParam.newBuilder().withCollectionName(COLLECTION_NAME).build()); // 移除或注释掉这一行

        SearchParam searchParam = SearchParam.newBuilder()
                .withCollectionName(COLLECTION_NAME)
                .withConsistencyLevel(ConsistencyLevelEnum.STRONG)
                .withMetricType(MetricType.L2)
                .withOutFields(Collections.singletonList(ID_FIELD))
                .withTopK(topK)
                .withVectors(Collections.singletonList(queryVector))
                .withVectorFieldName(VECTOR_FIELD)
                .withParams("{\"nprobe\": 10}")
                .build();

        R<SearchResults> respSearch = milvusClient.search(searchParam);

        // --- 关键修改：增加状态检查，防止NullPointerException ---
        if (respSearch.getStatus() != R.Status.Success.getCode()) {
            System.out.printf("Milvus 搜索失败: {}", respSearch.getMessage());
            // 抛出异常或返回空列表，让上层知道操作失败
            throw new RuntimeException("Milvus search failed: " + respSearch.getMessage());
        }

        SearchResultsWrapper wrapper = new SearchResultsWrapper(respSearch.getData().getResults());
        if (wrapper.getFieldData(ID_FIELD, 0) == null) {
            return Collections.emptyList();
        }

        return (List<Long>) wrapper.getFieldData(ID_FIELD, 0);
    }

    private void initKnowledgeBaseCollection() {
        R<Boolean> hasCollection = milvusClient.hasCollection(
                HasCollectionParam.newBuilder().withCollectionName(KB_COLLECTION_NAME).build()
        );
        if (hasCollection.getData()) {
            System.out.printf(">>> Milvus知识库Collection '{}' 已存在。", KB_COLLECTION_NAME);
            return;
        }

        // 定义字段
        FieldType idField = FieldType.newBuilder().withName(KB_ID_FIELD).withDataType(DataType.Int64).withPrimaryKey(true).withAutoID(true).build(); // 让Milvus自动生成ID
        FieldType contentField = FieldType.newBuilder().withName(KB_CONTENT_FIELD).withDataType(DataType.VarChar).withMaxLength(2000).build(); // 存储原文块
        FieldType vectorField = FieldType.newBuilder().withName(KB_VECTOR_FIELD).withDataType(DataType.FloatVector).withDimension(VECTOR_DIM).build();

        CreateCollectionParam param = CreateCollectionParam.newBuilder()
                .withCollectionName(KB_COLLECTION_NAME)
                .addFieldType(idField)
                .addFieldType(contentField)
                .addFieldType(vectorField)
                .build();
        milvusClient.createCollection(param);

        // 创建索引
        milvusClient.createIndex(CreateIndexParam.newBuilder()
                .withCollectionName(KB_COLLECTION_NAME)
                .withFieldName(KB_VECTOR_FIELD)
                .withIndexType(IndexType.IVF_FLAT)
                .withMetricType(MetricType.L2)
                .withExtraParam("{\"nlist\":128}")
                .build());

        System.out.printf(">>> Milvus知识库Collection '{}' 创建成功。", KB_COLLECTION_NAME);
    }

    // --- 新增：插入知识库向量的方法 ---
    public void insertKnowledgeChunk(String content, List<Float> vector) {
        List<String> contents = List.of(content);
        List<List<Float>> vectors = List.of(vector);

        List<InsertParam.Field> fields = new ArrayList<>();
        fields.add(new InsertParam.Field(KB_CONTENT_FIELD, contents));
        fields.add(new InsertParam.Field(KB_VECTOR_FIELD, vectors));

        InsertParam insertParam = InsertParam.newBuilder()
                .withCollectionName(KB_COLLECTION_NAME)
                .withFields(fields)
                .build();
        milvusClient.insert(insertParam);
    }

    // --- 新增：检索知识库的方法 ---
    public List<String> searchKnowledgeBase(List<Float> queryVector, int topK) {
        milvusClient.loadCollection(LoadCollectionParam.newBuilder().withCollectionName(KB_COLLECTION_NAME).build());

        SearchParam searchParam = SearchParam.newBuilder()
                .withCollectionName(KB_COLLECTION_NAME)
                .withMetricType(MetricType.L2)
                .withOutFields(List.of(KB_CONTENT_FIELD)) // 我们要取出原文
                .withTopK(topK)
                .withVectors(List.of(queryVector))
                .withVectorFieldName(KB_VECTOR_FIELD)
                .withParams("{\"nprobe\": 10}")
                .build();

        R<SearchResults> response = milvusClient.search(searchParam);

        if (response.getStatus() != R.Status.Success.getCode()) {
            throw new RuntimeException("搜索知识库失败: " + response.getMessage());
        }

        SearchResultsWrapper wrapper = new SearchResultsWrapper(response.getData().getResults());
        // 直接返回检索到的原文内容列表
        return (List<String>) wrapper.getFieldData(KB_CONTENT_FIELD, 0);
    }

    public long getKnowledgeBaseEntityCount() {
        R<GetCollectionStatisticsResponse> response = milvusClient.getCollectionStatistics(
                GetCollectionStatisticsParam.newBuilder()
                        .withCollectionName(KB_COLLECTION_NAME)
                        .build()
        );

        if (response.getStatus() != R.Status.Success.getCode()) {
            throw new RuntimeException("获取Collection统计信息失败: " + response.getMessage());
        }

        // 从返回的统计信息中找到 'row_count'
        return Long.parseLong(response.getData().getStatsList().stream()
                .filter(stat -> stat.getKey().equals("row_count"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("无法找到row_count统计信息"))
                .getValue());
    }
}