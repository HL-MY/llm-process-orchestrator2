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
import java.util.stream.Collectors;

@Service
public class LLMServiceImpl implements LLMService {

    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Value("${llm.api.url}")
    private String apiUrl;

    @Value("${llm.api.key}")
    private String apiKey;

    @Value("${llm.model.name}")
    private String modelName;

    // 新增：temperature 参数，默认值为 0.7
    @Value("${llm.api.temperature:0.7}")
    private float temperature;

    @Value("${llm.api.top_p:1.0}") // 将 top_p 默认值改为 1.0，以便优先使用 temperature
    private float topP;

    @Value("${llm.api.stop:}")
    private List<String> stop;


    public LLMServiceImpl(CloseableHttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public String callChatAPI(String persona, String userPrompt) throws IOException {
        HttpPost httpPost = new HttpPost(apiUrl);

        httpPost.setHeader("Authorization", "Bearer " + apiKey);
        httpPost.setHeader("Content-Type", "application/json");

        // --- 最终的智能请求体构建逻辑 ---
        StringBuilder jsonBodyBuilder = new StringBuilder();
        jsonBodyBuilder.append("{")
                .append("\"model\": \"").append(modelName).append("\",")
                .append("\"messages\": [")
                .append("  { \"role\": \"system\", \"content\": \"").append(escapeJson(persona)).append("\" },")
                .append("  { \"role\": \"user\", \"content\": \"").append(escapeJson(userPrompt)).append("\" }")
                .append("],")
                .append("\"stream\": false,")
                // 添加 temperature 参数
                .append("\"temperature\": ").append(temperature).append(",")
                // 添加 top_p 参数
                .append("\"top_p\": ").append(topP);

        // 如果配置了 stop 参数，则添加到请求体中
        if (stop != null && !stop.isEmpty() && !(stop.size() == 1 && stop.get(0).isEmpty())) {
            String stopJsonArray = stop.stream()
                    .map(s -> "\"" + escapeJson(s) + "\"")
                    .collect(Collectors.joining(", "));
            jsonBodyBuilder.append(", \"stop\": [").append(stopJsonArray).append("]");
        }

        // 根据模型名称判断是否需要添加特殊参数
        if ("qwen3-30b-a3b".equals(modelName)) {
            System.out.println("检测到特殊模型 '" + modelName + "'，正在使用豆包API兼容模式...");
            jsonBodyBuilder.append(",\"enable_thinking\": false");
        } else {
            System.out.println("正在使用标准模式调用模型 '" + modelName + "'...");
        }

        jsonBodyBuilder.append("}");

        String jsonBody = jsonBodyBuilder.toString();

        httpPost.setEntity(new StringEntity(jsonBody, StandardCharsets.UTF_8));

        return httpClient.execute(httpPost, response -> {
            int statusCode = response.getCode();
            if (statusCode != 200) {
                String errorBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                System.err.println("API请求失败！");
                System.err.println("状态码: " + statusCode);
                System.err.println("发送的请求体: " + jsonBody);
                System.err.println("收到的错误响应: " + errorBody);
                throw new IOException("API请求失败，状态码: " + statusCode + ", 错误信息: " + errorBody);
            }
            JsonNode rootNode = objectMapper.readTree(response.getEntity().getContent());
            return rootNode.path("choices").path(0).path("message").path("content").asText("未能解析出有效回复");
        });
    }

    @Override
    public String buildPersona(String personaTemplate, List<String> unfinishedProcesses) {
        if (unfinishedProcesses == null || unfinishedProcesses.isEmpty()) {
            return "你是一个任务助手，所有流程都已完成。";
        }
        String unfinishedStr = String.join("、", unfinishedProcesses);
        return personaTemplate.replace("{tasks}", unfinishedStr);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}