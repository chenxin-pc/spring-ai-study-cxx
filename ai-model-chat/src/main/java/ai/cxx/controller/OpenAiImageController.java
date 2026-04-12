package ai.cxx.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/openai")
public class OpenAiImageController {

    @Resource
    private OpenAiImageModel openaiImageModel;

    /**
     * 生成图片，使用方式：
     * http://localhost:8080/ai/openai/image/generate?prompt=武松骑着老虎写代码
     */
    @RequestMapping(value = "/image/generate", produces = "text/html;charset=UTF-8")
    public String generate(@RequestParam("prompt") String prompt) {
        ImageResponse response = openaiImageModel.call(
                new ImagePrompt(prompt, OpenAiImageOptions.builder()
                        .quality("hd")
                        .N(1)
                        .height(1024)
                        .width(1024).build())

        );
        String url = response.getResult().getOutput().getUrl();
        return "<img src=\"" + url + "\" />";
    }

}
