package org.example.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.example.service.LLMService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author hull
 * @since 2025/9/17 11:35
 */
@Service // 声明这是一个服务类
public class LLMServiceImpl implements LLMService {

    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;

    // 从 application.properties 文件中注入配置值
    @Value("${llm.api.url}")
    private String apiUrl;

    @Value("${llm.api.key}")
    private String apiKey;

    @Value("${llm.model.name}")
    private String modelName;

    // 构造函数注入依赖
    public LLMServiceImpl(CloseableHttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public String callChatAPI(String persona, String userPrompt) throws IOException {
        HttpPost httpPost = new HttpPost(apiUrl);

        // 设置请求头
        httpPost.setHeader("Authorization", "Bearer " + apiKey);
        httpPost.setHeader("Content-Type", "application/json");

        // 构建请求体 JSON
        String jsonBody = "{"
                + "\"model\": \"" + modelName + "\","
                + "\"messages\": ["
                + "  { \"role\": \"system\", \"content\": \"" + escapeJson(persona) + "\" },"
                + "  { \"role\": \"user\", \"content\": \"" + escapeJson(userPrompt) + "\" }"
                + "],"
                + "\"stream\": false"
                + "}";

        httpPost.setEntity(new StringEntity(jsonBody, StandardCharsets.UTF_8));

        // 执行请求并解析响应
        return httpClient.execute(httpPost, response -> {
            int statusCode = response.getCode();
            if (statusCode != 200) {
                String errorBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                throw new IOException("API请求失败，状态码: " + statusCode + ", 错误信息: " + errorBody);
            }
            JsonNode rootNode = objectMapper.readTree(response.getEntity().getContent());
            // 根据不同模型的返回结构，可能需要调整这里的路径
            return rootNode.path("choices").path(0).path("message").path("content").asText("未能解析出有效回复");
        });
    }

    @Override
    public String buildPersona(List<String> unfinishedProcesses) {
        if (unfinishedProcesses.isEmpty()) {
            return "你是一个任务助手，所有流程都已完成。";
        }
        String unfinishedStr = String.join("、", unfinishedProcesses);
        return String.format(
                "你是一个项目流程助手。你的任务是根据用户的指令推进流程。当前还剩下以下流程未完成：%s。" +
                        "当你完成某个流程后，你的回答必须包含'我已完成流程[流程名]'这个短语，例如：'好的，我已完成流程数据清洗'。",
                unfinishedStr
        );
    }

    // 一个简单的工具方法，用于转义 JSON 字符串中的特殊字符
    private String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
