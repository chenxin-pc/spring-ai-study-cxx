package ai.cxx.service;

import ai.cxx.controller.QwenEmbeddingClient;
import io.milvus.client.MilvusClient;
import io.milvus.client.MilvusServiceClient;
import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.grpc.DataType;
import io.milvus.grpc.FieldData;
import io.milvus.grpc.SearchResultData;
import io.milvus.grpc.SearchResults;
import io.milvus.param.*;
import io.milvus.param.collection.*;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.param.index.CreateIndexParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;

/**
 * Milvus向量数据库服务
 * 提供向量存储、检索等功能
 */
@Service
public class MilvusService {

    private static final Logger log = LoggerFactory.getLogger(MilvusService.class);

    // 配置 Milvus 地址
    @Value("${milvus.host:localhost}")
    private String host;

    @Value("${milvus.port:19530}")
    private int port;

    @Value("${milvus.default-collection:meeting_summary_test}")
    private String defaultCollectionName;

    @Value("${milvus.vector-dim:1152}")
    private int vectorDim; // 向量维度，需与你的模型一致

    private MilvusClient milvusClient;

    /**
     * 构造函数
     * @param milvusClient Milvus客户端实例
     */
    public MilvusService(MilvusClient milvusClient) {
        this.milvusClient = milvusClient;
        log.info("Milvus client injected via constructor");
    }

    /**
     * 默认构造函数（用于Spring Boot）
     */
    public MilvusService() {
        log.info("MilvusService created with default constructor");
    }

    /**
     * 获取Milvus客户端，如果未初始化则创建
     * @return MilvusClient实例
     */
    private MilvusClient getMilvusClient() {
        if (this.milvusClient == null) {
            this.milvusClient = createMilvusClient();
            log.info("Milvus client created successfully");
        }
        return this.milvusClient;
    }

    /**
     * 初始化Milvus客户端（由@PostConstruct调用）
     */
    @PostConstruct
    public void init() {
        if (this.milvusClient == null) {
            log.info("Initializing Milvus client with host: {}, port: {}", host, port);
            this.milvusClient = createMilvusClient();
            log.info("Milvus client initialized successfully");
        }
    }

    /**
     * 创建Milvus客户端
     * @return MilvusClient实例
     */
    private MilvusClient createMilvusClient() {
        return new MilvusServiceClient(
                ConnectParam.newBuilder()
                        .withHost(host)
                        .withPort(port)
                        .build()
        );
    }

    /**
     * 设置Milvus客户端（用于测试）
     * @param milvusClient Milvus客户端实例
     */
    public void setMilvusClient(MilvusClient milvusClient) {
        this.milvusClient = milvusClient;
        log.info("Milvus client set via setter");
    }

    /**
     * 创建集合
     * @param collectionName 集合名称
     */
    public void createCollection(String collectionName) {
        try {
            // 检查是否存在，存在则删除
            if (getMilvusClient().hasCollection(HasCollectionParam.newBuilder().withCollectionName(collectionName).build()).getData()) {
                getMilvusClient().dropCollection(DropCollectionParam.newBuilder().withCollectionName(collectionName).build());
                log.info("Collection {} already exists, dropping it", collectionName);
            }

            // 定义字段
            List<FieldType> fields = new ArrayList<>();
            // 主键 ID (自增)
            fields.add(FieldType.newBuilder()
                    .withName("id")
                    .withDataType(DataType.Int64)
                    .withPrimaryKey(true)
                    .withAutoID(true)
                    .build());

            // 向量字段
            fields.add(FieldType.newBuilder()
                    .withName("embedding")
                    .withDataType(DataType.FloatVector)
                    .withDimension(vectorDim)
                    .build());

            // 标量字段
            fields.add(FieldType.newBuilder()
                    .withName("code")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(64)
                    .build());

            // 文本元数据
            fields.add(FieldType.newBuilder()
                    .withName("text")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(1024)
                    .build());

            // 创建集合
            getMilvusClient().createCollection(CreateCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFieldTypes(fields)
                    .withConsistencyLevel(ConsistencyLevelEnum.STRONG)
                    .build());

            log.info("Collection {} created successfully", collectionName);

            // 创建索引 (必须建索引才能检索)
            // 使用 HNSW 索引，适合高性能检索
            getMilvusClient().createIndex(CreateIndexParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFieldName("embedding")
                    .withIndexType(IndexType.HNSW)
                    .withMetricType(MetricType.L2) // 欧氏距离
                    .withExtraParam("{\"M\":16,\"efConstruction\":200}") // 索引参数
                    .build());

            log.info("Embedding index created successfully for collection {}", collectionName);

            getMilvusClient().createIndex(CreateIndexParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFieldName("code")
                    .withIndexType(IndexType.AUTOINDEX)
                    .build());

            log.info("Code scalar index created successfully for collection {}", collectionName);
        } catch (Exception e) {
            log.error("Failed to create collection {}", collectionName, e);
            throw new RuntimeException("Failed to create collection", e);
        }
    }

    /**
     * 插入数据
     * @param code 代码
     * @param text 文本
     * @param collectionName 集合名称
     */
    public void insertData(String code, String text, String collectionName) {
        try {
            // 设置字段值
            float[] embeddingArray = QwenEmbeddingClient.getEmbedding(text);
            List<Float> embedding = convertToFloatList(embeddingArray);
            List<List<Float>> vectors = new ArrayList<>();
            vectors.add(embedding);

            // 从模型中获取向量
            List<InsertParam.Field> fields = new ArrayList<>();
            fields.add(new InsertParam.Field("embedding", vectors));
            List<String> codes = new ArrayList<>();
            codes.add(code);
            List<String> texts = new ArrayList<>();
            texts.add(text);
            fields.add(new InsertParam.Field("code", codes));
            fields.add(new InsertParam.Field("text", texts));
            
            // 插入数据
            getMilvusClient().insert(InsertParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFields(fields)
                    .build());
            
            log.info("Data inserted successfully into collection {}", collectionName);
        } catch (Exception e) {
            log.error("Failed to insert data into collection {}", collectionName, e);
            throw new RuntimeException("Failed to insert data", e);
        }
    }

    /**
     * 加载集合到内存
     * @param collectionName 集合名称
     */
    public void loadCollection(String collectionName) {
        try {
            getMilvusClient().loadCollection(LoadCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .build());
            log.info("Collection {} loaded into memory successfully", collectionName);
        } catch (Exception e) {
            log.error("Failed to load collection {}", collectionName, e);
            throw new RuntimeException("Failed to load collection", e);
        }
    }

    /**
     * 搜索向量
     * @param text 搜索文本
     * @param collectionName 集合名称
     * @return 搜索结果
     */
    public List<SearchResult> searchVector(String text, String collectionName) {
        try {
            List<Float> queryVector = new ArrayList<>();
            float[] embedding = QwenEmbeddingClient.getEmbedding(text);
            queryVector = convertToFloatList(embedding);

            R<SearchResults> resultsWrapper = getMilvusClient().search(SearchParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFloatVectors(Arrays.asList(queryVector))
                    .withMetricType(MetricType.L2)
                    .withTopK(3)
                    .withVectorFieldName("embedding")
                    .addOutField("code")
                    .addOutField("text")
                    .build());

            if (resultsWrapper.getStatus() != R.Status.Success.getCode() || resultsWrapper.getData() == null) {
                log.error("Search failed: {}", resultsWrapper.getMessage());
                throw new RuntimeException("Search failed: " + resultsWrapper.getMessage());
            }

            SearchResultData results = resultsWrapper.getData().getResults();
            log.info("Search completed, found {} results", results.getScoresCount());

            // 处理搜索结果
            return processSearchResults(results);
        } catch (Exception e) {
            log.error("Failed to search vector", e);
            throw new RuntimeException("Failed to search vector", e);
        }
    }

    /**
     * 删除集合
     * @param collectionName 集合名称
     */
    public void dropCollection(String collectionName) {
        try {
            if (getMilvusClient().hasCollection(HasCollectionParam.newBuilder()
                    .withCollectionName(collectionName).build()).getData()) {
                getMilvusClient().dropCollection(DropCollectionParam.newBuilder()
                        .withCollectionName(collectionName)
                        .build());
                log.info("Collection {} dropped successfully", collectionName);
            } else {
                log.warn("Collection {} does not exist", collectionName);
            }
        } catch (Exception e) {
            log.error("Failed to drop collection {}", collectionName, e);
            throw new RuntimeException("Failed to drop collection", e);
        }
    }

    /**
     * 将float数组转换为List<Float>
     * @param array float数组
     * @return List<Float>
     */
    protected List<Float> convertToFloatList(float[] array) {
        List<Float> list = new ArrayList<>(array.length);
        for (float value : array) {
            list.add(value);
        }
        return list;
    }

    /**
     * 处理搜索结果
     * @param results 搜索结果数据
     * @return 处理后的搜索结果列表
     */
    protected List<SearchResult> processSearchResults(SearchResultData results) {
        List<SearchResult> searchResults = new ArrayList<>();

        if (results == null) {
            log.warn("SearchResultData is null");
            return searchResults;
        }

        // 获取分数和 ID
        List<Float> scores = results.getScoresList();
        if (scores == null || scores.isEmpty()) {
            log.info("No results found");
            return searchResults;
        }

        // 检查IDs是否存在
        if (results.getIds() == null || results.getIds().getIntId() == null) {
            log.warn("SearchResultData has no IDs");
            return searchResults;
        }

        List<Long> ids = results.getIds().getIntId().getDataList();
        if (ids == null || ids.isEmpty()) {
            log.warn("SearchResultData has no ID data");
            return searchResults;
        }

        // 获取标量字段数据列表
        List<FieldData> fieldsData = results.getFieldsDataList();
        if (fieldsData != null) {
            log.debug("Returned field count: {}", fieldsData.size());
        }

        int rowCount = scores.size();

        for (int i = 0; i < rowCount && i < ids.size(); i++) {
            SearchResult result = new SearchResult();
            result.setId(ids.get(i));
            result.setScore(scores.get(i));

            // 从 fieldsData 中提取 code 和 text
            if (fieldsData != null) {
                for (FieldData fd : fieldsData) {
                    if (fd == null) {
                        continue;
                    }
                    if ("code".equals(fd.getFieldName()) && fd.getScalars() != null && fd.getScalars().getStringData() != null) {
                        result.setCode(fd.getScalars().getStringData().getData(i));
                    } else if ("text".equals(fd.getFieldName()) && fd.getScalars() != null && fd.getScalars().getStringData() != null) {
                        result.setText(fd.getScalars().getStringData().getData(i));
                    }
                }
            }

            searchResults.add(result);
        }

        return searchResults;
    }

    /**
     * 搜索结果类
     */
    public static class SearchResult {
        private long id;
        private float score;
        private String code;
        private String text;

        // Getters and setters
        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public float getScore() {
            return score;
        }

        public void setScore(float score) {
            this.score = score;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        @Override
        public String toString() {
            return "SearchResult{" +
                    "id=" + id +
                    ", score=" + score +
                    ", code='" + code + '\'' +
                    ", text='" + text + '\'' +
                    '}';
        }
    }
}
