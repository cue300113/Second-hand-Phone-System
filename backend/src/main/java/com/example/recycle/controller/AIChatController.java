package com.example.recycle.controller;

import com.example.recycle.model.ChatRequest;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI 智能咨询控制器
 * 使用 DeepSeek API 提供手机回收相关的智能问答
 */
@RestController
@RequestMapping("/api/ai")
public class AIChatController {

    private static final String SYSTEM_PROMPT = """
            你是一个专业的二手手机回收顾问，名字叫"小回"。
            你的职责是：
            1. 为用户解答二手手机回收相关的问题（估价、流程、注意事项等）
            2. 提供手机型号推荐、市场价格参考
            3. 介绍回收流程、环保知识
            4. 帮助用户判断手机成色、评估电池健康度
            5. 回答关于数据清除、隐私保护的问题

            要求：
            - 回答简洁友好，使用中文
            - 如果不确定的问题，诚实告知
            - 遇到与手机回收无关的问题，礼貌引导回到回收话题
            - 回答控制在 300 字以内
            """;

    private final ChatClient chatClient;

    public AIChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@Valid @RequestBody ChatRequest request) {
        try {
            // 构建消息列表：系统提示 + 历史对话 + 当前消息
            List<Message> messages = new ArrayList<>();

            // 添加历史对话
            if (request.history() != null) {
                for (var h : request.history()) {
                    if ("user".equals(h.role())) {
                        messages.add(new UserMessage(h.content()));
                    } else if ("assistant".equals(h.role())) {
                        messages.add(new AssistantMessage(h.content()));
                    }
                }
            }

            // 添加当前用户消息
            messages.add(new UserMessage(request.message()));

            // 调用 DeepSeek API
            String reply = chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();

            return Map.of("reply", reply != null ? reply : "抱歉，我暂时无法回答，请稍后再试。");

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI 服务调用失败：" + e.getMessage()
            );
        }
    }
}