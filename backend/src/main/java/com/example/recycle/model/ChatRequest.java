package com.example.recycle.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * AI 咨询请求
 *
 * @param message  用户当前消息
 * @param history  对话历史（可选），每条含 role (user/assistant) 和 content
 */
public record ChatRequest(
        @NotBlank String message,
        List<HistoryMessage> history
) {
    public record HistoryMessage(String role, String content) {
    }
}