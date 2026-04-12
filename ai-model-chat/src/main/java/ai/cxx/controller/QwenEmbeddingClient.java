package ai.cxx.controller;

import com.google.gson.*;
import okhttp3.*;
import org.apache.avro.data.Json;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * https://help.aliyun.com/zh/model-studio/embedding?scm=20140722.S_help%40%40文档%40%402842587._.ID_help%40%40文档%40%402842587-RL_Embedding-LOC_doc%7EUND%7Eab-OR_ser-PAR1_212a5d3d17759781416507394d3b46-V_4-PAR3_r-RE_new12-P0_1-P1_0&spm=a2c4g.11186623.help-search.i36#2fae8599d8y52
 */
public class QwenEmbeddingClient {

    private static final String API_URL = "https://dashscope.aliyuncs.com/api/v1/services/embeddings/multimodal-embedding/multimodal-embedding";
    private static final String API_KEY = "sk-ad07548a88c74e878035a72bf961c687"; // 替换为你的 Key

    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();

    /**
     *
     * curl --silent --location --request POST 'https://dashscope.aliyuncs.com/api/v1/services/embeddings/multimodal-embedding/multimodal-embedding' \
     * --header "Authorization: Bearer $DASHSCOPE_API_KEY" \
     * --header 'Content-Type: application/json' \
     * --data '{
     *     "model": "tongyi-embedding-vision-plus",
     *     "input": {
     *         "contents": [
     *             {"text": "多模态向量模型"},
     *             {"image": "https://img.alicdn.com/imgextra/i3/O1CN01rdstgY1uiZWt8gqSL_!!6000000006071-0-tps-1970-356.jpg"},
     *             {"video": "https://help-static-aliyun-doc.aliyuncs.com/file-manage-files/zh-CN/20250107/lbcemt/new+video.mp4"},
     *             {"multi_images": [
     *                 "https://img.alicdn.com/imgextra/i2/O1CN019eO00F1HDdlU4Syj5_!!6000000000724-2-tps-2476-1158.png",
     *                 "https://img.alicdn.com/imgextra/i2/O1CN01dSYhpw1nSoamp31CD_!!6000000005089-2-tps-1765-1639.png"
     *                 ]
     *               }
     *         ]
     *     }
     * }'
     * 获取单条文本的向量
     * @param text 输入文本
     * @return 向量数组
     */
    public static float[] getEmbedding(String text) throws IOException {
        // 构建请求体
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", "tongyi-embedding-vision-plus-2026-03-06");

        // 输入参数
        JsonObject textObject = new JsonObject();
        textObject.addProperty("text", text);

        JsonArray contents = new JsonArray();
        contents.add(textObject);

        JsonObject input = new JsonObject();
        input.add("contents", contents);

        requestBody.add("input", input);

        // 参数配置 (可选)
//        JsonObject parameters = new JsonObject();
//        parameters.addProperty("text_type", "query"); // 可选: query 或 document
//        requestBody.add("parameters", parameters);

        // 构建 HTTP 请求
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody.toString(), MediaType.get("application/json")))
                .build();

        // 执行请求
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API 请求失败: " + response.message());
            }

            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            // 解析返回结果
            if (jsonResponse.has("output") && jsonResponse.getAsJsonObject("output").has("embeddings")) {
                JsonArray embeddings = jsonResponse.getAsJsonObject("output").getAsJsonArray("embeddings");
                if (embeddings.size() > 0) {
                    JsonArray vector = embeddings.get(0).getAsJsonObject().getAsJsonArray("embedding");
                    return jsonToFloatArray(vector);
                }
            }
            throw new IOException("API 返回数据格式异常");
        }
    }

    /**
     * 批量获取向量
     * @param texts 文本列表
     * @return 向量列表
     */
    public static List<float[]> getBatchEmbedding(List<String> texts) throws IOException {
        List<float[]> result = new ArrayList<>();
        for (String text : texts) {
            result.add(getEmbedding(text));
        }
        return result;
    }

    // 辅助方法：将 JsonArray 转换为 float[]
    private static float[] jsonToFloatArray(JsonArray array) {
        float[] vector = new float[array.size()];
        for (int i = 0; i < array.size(); i++) {
            vector[i] = array.get(i).getAsFloat();
        }
        return vector;
    }

    // 测试主方法
    public static void main(String[] args) {
        try {
            QwenEmbeddingClient client = new QwenEmbeddingClient();
            float[] vector = client.getEmbedding("这是工业界最优雅的解决方案，适用于对实时性要求极高的场景。它的核心思想是：不让新旧数据长期共存，而是通过一个实时管道，让数据在后台“静默”地完成模型切换。");
            System.out.println("向量维度: " + vector.length);
            System.out.println("前5个值: " + java.util.Arrays.toString(java.util.Arrays.copyOf(vector, 5)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}