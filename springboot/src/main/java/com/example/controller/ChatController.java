package com.example.controller;

import com.example.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ChatController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    private final ZhiPuAiChatModel chatModel;
    
    @Value("${spring.ai.zhipuai.api-key}")
    private String apiKey;
    
//    @Value("${spring.ai.zhipuai.base-url}")
//    private String baseUrl;

    @Autowired
    public ChatController(ZhiPuAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Result generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        logger.info("接收到AI请求，消息：{}", message);
        logger.info("当前API密钥：{}", apiKey);
//        logger.info("当前Base URL：{}", baseUrl);
        
        try {
            String response = this.chatModel.call(message);
            logger.info("AI响应成功: {}", response);
            Map<String, Object> data = new HashMap<>();
            data.put("generation", response);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("调用智谱AI时发生错误：", e);
            return Result.error("500", "AI服务暂时不可用: " + e.getMessage());
        }
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        logger.info("接收到AI流式请求，消息：{}", message);
        try {
            var prompt = new Prompt(new UserMessage(message));
            return this.chatModel.stream(prompt);
        } catch (Exception e) {
            logger.error("调用智谱AI流式接口时发生错误：", e);
            throw e;
        }
    }
}