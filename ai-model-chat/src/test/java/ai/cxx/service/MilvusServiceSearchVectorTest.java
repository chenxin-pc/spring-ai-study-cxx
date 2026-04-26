package ai.cxx.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "milvus.host=localhost",
    "milvus.port=19530",
    "milvus.default-collection=meeting_summary_test",
    "milvus.vector-dim=1152"
})
class MilvusServiceSearchVectorTest {

    @Autowired
    private MilvusService milvusService;

    @Test
    void testSearchVector() {
        // 准备入参
        String searchText = "股票";
        String collectionName = "meeting_summary_test";

        // 执行真实调用
        List<MilvusService.SearchResult> results = milvusService.searchVector(searchText, collectionName);

        // 输出真实结果
        System.out.println("========== 查询结果 ==========");
        System.out.println("搜索文本: " + searchText);
        System.out.println("集合名称: " + collectionName);
        System.out.println("查询结果数量: " + (results != null ? results.size() : 0));
        if (results != null && !results.isEmpty()) {
            for (int i = 0; i < results.size(); i++) {
                MilvusService.SearchResult result = results.get(i);
                System.out.println("\n结果 " + (i + 1) + ":");
                System.out.println("  ID: " + result.getId());
                System.out.println("  Score: " + result.getScore());
                System.out.println("  Code: " + result.getCode());
                System.out.println("  Text: " + result.getText());
            }
        }
        System.out.println("==============================");

        // 验证返回结果
        assertNotNull(results);
        assertFalse(results.isEmpty(), "查询结果不应为空");
        assertEquals(collectionName, "meeting_summary_test", "集合名称验证");
    }

    @Test
    void testSearchVectorWithException() {
        // 准备无效参数触发异常
        String invalidCollection = "non_existent_collection_" + System.currentTimeMillis();

        // 验证异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            milvusService.searchVector("测试", invalidCollection);
        });

        System.out.println("异常信息: " + exception.getMessage());
        assertTrue(exception.getMessage().contains("Failed to search vector") || exception.getMessage().contains("Search failed"));
    }
}