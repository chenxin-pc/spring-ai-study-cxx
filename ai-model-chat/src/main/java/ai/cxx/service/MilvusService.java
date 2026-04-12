package ai.cxx.service;


import ai.cxx.controller.QwenEmbeddingClient;
import io.milvus.client.MilvusServiceClient;
import io.milvus.grpc.FieldData;
import io.milvus.grpc.SearchResultData;
import io.milvus.grpc.SearchResults;
import io.milvus.param.ConnectParam;


import io.milvus.client.MilvusClient;
import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.grpc.DataType;
import io.milvus.param.*;
import io.milvus.param.collection.*;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.param.index.CreateIndexParam;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class MilvusService {

    // 配置 Milvus 地址
    private static final String HOST = "localhost";
    private static final int PORT = 19530;
    private static final String COLLECTION_NAME = "java_demo_collection";
    private static final int VECTOR_DIM = 1152; // 向量维度，需与你的模型一致


    private static MilvusClient createMilvusClient() {
        return new MilvusServiceClient(
                ConnectParam.newBuilder()
                        .withHost(HOST)
                        .withPort(PORT)
                        .build()
        );
    }

    public static void createCollection(String collectionName) {

        MilvusClient client = createMilvusClient();

        // 检查是否存在，存在则删除
        if (client.hasCollection(HasCollectionParam.newBuilder().withCollectionName(collectionName).build()).getData()) {
            client.dropCollection(DropCollectionParam.newBuilder().withCollectionName(collectionName).build());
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
                .withDimension(VECTOR_DIM)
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
        client.createCollection(CreateCollectionParam.newBuilder()
                .withCollectionName(collectionName)
                .withFieldTypes(fields)
                .withConsistencyLevel(ConsistencyLevelEnum.STRONG)
                .build());

        System.out.println("✅ 集合创建成功");

        // 3. 创建索引 (必须建索引才能检索)
        // 使用 HNSW 索引，适合高性能检索
        client.createIndex(CreateIndexParam.newBuilder()
                .withCollectionName(collectionName)
                .withFieldName("embedding")
                .withIndexType(IndexType.HNSW)
                .withMetricType(MetricType.L2) // 欧氏距离
                .withExtraParam("{\"M\":16,\"efConstruction\":200}") // 索引参数
                .build());

        System.out.println("✅ 索引创建成功");

        client.createIndex(CreateIndexParam.newBuilder()
                .withCollectionName(collectionName)
                .withFieldName("code")
                .withIndexType(IndexType.AUTOINDEX)
                .build());

        System.out.println("✅ code 标量索引创建成功");
    }

    public static void insertData(String code, String text, String collectionName) throws Exception {
        MilvusClient client = createMilvusClient();
        //设置字段值
        float[] embeddingArray = QwenEmbeddingClient.getEmbedding(text);
        List<Float> embedding = new ArrayList<>();
        for (float value : embeddingArray) {
            embedding.add(value);
        }
        List<List<Float>> vectors = new ArrayList<>();
        vectors.add(embedding);

        //从模型中获取向量
        List<InsertParam.Field> fields = new ArrayList<>();
        fields.add(new InsertParam.Field("embedding", vectors));
        List<String> codes = new ArrayList<>();
        codes.add(code);
        List<String> texts = new ArrayList<>();
        texts.add(text);
        fields.add(new InsertParam.Field("code", codes));
        fields.add(new InsertParam.Field("text", texts));
        //插入数据
        client.insert(InsertParam.newBuilder()
                .withCollectionName(collectionName)
                .withFields(fields)
                .build());
        System.out.println("✅ 数据插入成功");
    }

    public static void loadCollection(String loadCollectionName) {

        MilvusClient client = createMilvusClient();

        client.loadCollection(LoadCollectionParam.newBuilder()
                .withCollectionName(loadCollectionName)
                .build());
        System.out.println("✅ 集合已加载到内存");
    }

    // ... existing code ...

    public  static void searchVector(String text, String collectionName) throws IOException {
        MilvusClient client = createMilvusClient();

        List<Float> queryVector = new ArrayList<>();
        try {
            float[] embedding = QwenEmbeddingClient.getEmbedding(text);
            for (float f : embedding) {
                queryVector.add(f);
            }
        } catch (Exception e) {
            System.err.println("❌ 生成向量失败: " + e.getMessage());
            return;
        }

        R<SearchResults> resultsWrapper = client.search(SearchParam.newBuilder()
                .withCollectionName(collectionName)
                .withFloatVectors(Arrays.asList(queryVector))
                .withMetricType(MetricType.L2)
                .withTopK(3)
                .withVectorFieldName("embedding")
                .addOutField("code")
                .addOutField("text")
                .build());

        if (resultsWrapper.getStatus() != R.Status.Success.getCode() || resultsWrapper.getData() == null) {
            System.err.println("❌ 搜索失败: " + resultsWrapper.getMessage());
            return;
        }

        SearchResultData results = resultsWrapper.getData().getResults();
        System.out.println("\n🔍 搜索结果：");

        // 1. 获取分数和 ID
        List<Float> scores = results.getScoresList();
        List<Long> ids = results.getIds().getIntId().getDataList();

        // 2. 获取标量字段数据列表
        List<FieldData> fieldsData = results.getFieldsDataList();
        System.out.println("返回的字段数量: " + fieldsData.size());
        for (FieldData fd : fieldsData) {
            System.out.println(" - 字段名: " + fd.getFieldName());
        }

        int rowCount = scores.size();
        if (rowCount == 0) {
            System.out.println("未找到相关结果");
            return;
        }

        for (int i = 0; i < rowCount; i++) {
            System.out.println("\n--- 结果 " + (i + 1) + " ---");
            System.out.println("ID: " + ids.get(i));
            System.out.println("相似度分数: " + scores.get(i));

            // 3. 手动从 fieldsData 中提取 code 和 text
            for (FieldData fd : fieldsData) {
                if ("code".equals(fd.getFieldName())) {
                    System.out.println("股票代码: " + fd.getScalars().getStringData().getData(i));
                } else if ("text".equals(fd.getFieldName())) {
                    System.out.println("相关内容: " + fd.getScalars().getStringData().getData(i));
                }
            }
        }
    }

// ... existing code ...


    public static void dropCollection(String collectionName) {
        MilvusClient client = createMilvusClient();

        if (client.hasCollection(HasCollectionParam.newBuilder()
                .withCollectionName(collectionName).build()).getData()) {
            client.dropCollection(DropCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .build());
            System.out.println("✅ 集合 [" + collectionName + "] 删除成功");
        } else {
            System.out.println("⚠️ 集合 [" + collectionName + "] 不存在");
        }
    }

    public static void main(String[] args) throws Exception {
        String collection = "meeting_summary_test";
        //createCollection(collection);
        //initData(collection);
        //loadCollection(collection);
        searchVector("电池",collection);

    }

    // ... existing code ...

    private static void initData(String collection) throws Exception {
        String minutes1 = "【腾讯控股业绩讨论】\n" +
                "分析师：腾讯Q3游戏业务同比增长25%，主要得益于《王者荣耀》国际版的强劲表现。\n" +
                "CEO马化腾：我们在AI领域的投入将持续增加，预计明年AI相关收入占比将达到10%。\n" +
                "CFO刘炽平：云服务业务利润率提升至18%，企业客户数量增长40%。\n" +
                "投资建议：维持买入评级，目标价450港元。";

        String minutes2 = "【宁德时代战略会议】\n" +
                "董事长曾毓群：新一代麒麟电池量产进度超预期，能量密度提升30%。\n" +
                "市场总监：与特斯拉签订新的五年供货协议，预计年供应量达到50GWh。\n" +
                "财务总监：上半年净利润同比增长180%，毛利率保持在22%以上。\n" +
                "技术负责人：固态电池研发进展顺利，计划2026年实现小规模量产。";

        String minutes3 = "【贵州茅台股东大会】\n" +
                "董事长丁雄军：直销渠道占比提升至45%，数字化营销效果显著。\n" +
                "销售总监：茅台酒终端价格稳定在2800-3000元区间，市场需求旺盛。\n" +
                "财务数据显示：前三季度营收增长16.5%，净利润增长19.2%。\n" +
                "分红方案：拟每股派发现金红利25元，创历史新高。";

        // --- 新增的三条电池相关数据 ---
        String minutes4 = "【比亚迪电池技术发布会】\n" +
                "技术总监：第二代刀片电池正式亮相，体积利用率突破70%。\n" +
                "安全测试：成功通过针刺实验，表面温度控制在30摄氏度以内。\n" +
                "产能规划：重庆新工厂将于下月投产，预计年产20GWh磷酸铁锂电池。\n" +
                "海外合作：正在与欧洲某头部车企洽谈长单，意向金额超百亿。";

        String minutes5 = "【赣锋锂业资源战略会】\n" +
                "董事长李良彬：阿根廷Cauchari-Olaroz盐湖项目二期工程已启动。\n" +
                "市场分析：碳酸锂价格企稳回升，下游动力电池排产明显增加。\n" +
                "回收业务：电池回收板块收入同比增长50%，成为新的利润增长点。\n" +
                "技术突破：半固态电池已在部分高端车型上实现装车交付。";

        String minutes6 = "【阳光电源储能业务研讨会】\n" +
                "产品专家：PowerTitan 3.0液冷储能系统发布，循环寿命提升至15000次。\n" +
                "市场反馈：大储市场需求爆发，海外订单已排至明年二季度。\n" +
                "技术路线：重点布局钠离子电池在储能场景的应用，降低成本30%。\n" +
                "财务目标：储能系统出货量今年有望突破50GWh，占据全球市场份额第一。";

//        insertData("HK_0700", minutes1, collection);
//        insertData("SZ_300750", minutes2, collection);
//        insertData("SH_600519", minutes3, collection);

        // 插入新增的电池相关数据
        insertData("SZ_002594", minutes4, collection); // 比亚迪
        insertData("SZ_002460", minutes5, collection); // 赣锋锂业
        insertData("SZ_300274", minutes6, collection); // 阳光电源

        System.out.println("\n✅ 六条测试数据（含电池专题）插入完成！");
    }

}
