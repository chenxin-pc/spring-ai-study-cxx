package ai.cxx.controller;

import ai.cxx.service.MilvusService;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai/milvus")
public class MilvusController {

    @Autowired
    private MilvusService milvusService;


    /**
     * 创建集合
     */
    @PostMapping("/create")
    public String uploadMinutes(@RequestParam String collectionName) {
        milvusService.createCollection(collectionName);
        return "✅ 会议纪要上传成功";
    }

    /**
     * 删除集合
     */
    @PostMapping("/upload")
    public String uploadMinutes(@RequestParam("code") String code, @RequestParam("text") String text,@RequestParam("collectionName") String collectionName) throws Exception {
        milvusService.insertData(code, text,collectionName);
        return "✅ 会议纪要上传成功";
    }

    /**
     * 加载集合
     */
    @PostMapping("/load")
    public String loadCollection(@RequestParam String loadCollectionName) {
        milvusService.loadCollection(loadCollectionName);
        return "✅ 已加载";
    }

    /**
     *  删除集合
     */
    @PostMapping("/delete")
    public String dropCollection(String loadCollectionName) {
        milvusService.dropCollection(loadCollectionName);
        return "✅ 会议纪要上传成功";
    }
}
