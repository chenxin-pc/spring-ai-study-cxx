package ai.cxx.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * OpenAi 聊天机器人
 * @author hxstrive.com
 */
@RestController
@RequestMapping("/ai/openai")
public class OpenAiChatController {

    // 注入ChatClient.Builder，用于创建ChatClient实例
    @Resource
    private ChatClient.Builder builder;

    // 简单用法：
    // http://localhost:8080/ai/openai/chat?message=用中文介绍自己
    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message) {

        ChatClient chatClient = builder.build();
        String response = chatClient.prompt(message).call().content();
        System.out.println(response);
        return response;
    }

    // 流式用法：
    // http://localhost:8080/ai/openai/chat-stream?message=用中文介绍自己
    @GetMapping("/chat-stream")
    public Flux<String> chatStream(@RequestParam("message") String message) {
        return builder.build().prompt(message).stream().content();
    }
}
