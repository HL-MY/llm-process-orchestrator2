package org.example.service.impl;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author hull
 * @since 2025/9/26 15:27
 */
@Service
public class QianwenServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(QianwenServiceImpl.class);

    // 使用线程安全的 ConcurrentHashMap 来存储和管理多路通话的上下文
    private final Map<String, List<Message>> conversationHistory = new ConcurrentHashMap<>();

    // 从 application.properties 或 yml 文件中注入您的 API Key
    @Value("${llm.alibaba.api_key}")
    private String apiKey;

    /**
     * 主调用方法，用于处理一次对话
     * @param callUuid        通话的唯一标识符
     * @param userContent     用户本轮说的内容
     * @return 大模型返回的文本内容
     */
    public String chat(String callUuid, String userContent, String modelName) {
        try {
            // 步骤 1: 获取或初始化当前通话的会话历史
            // computeIfAbsent 保证了线程安全，只有当 callUuid 不存在时，才会创建新的 List
            List<Message> messageList = conversationHistory.computeIfAbsent(callUuid, k -> {
                log.info("为 callUuid: {} 创建新的会话历史.", k);
                List<Message> initialMessages = new ArrayList<>();
                return initialMessages;
            });

            // 步骤 2: 将当前用户的输入添加到会话历史中
            messageList.add(Message.builder()
                    .role(Role.USER.getValue())
                    .content(userContent)
                    .build());

            // 步骤 3: 根据 DTO 的配置，构建模型的动态参数


            // 步骤 4: 构建 SDK 需要的 GenerationParam 对象
            GenerationParam generationParam = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(modelName) // 从 DTO 动态获取模型名称
                    .messages(messageList) // 传入包含完整历史的会话列表
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE) // 设置返回格式// 传入动态参数
                    .build();

            // 步骤 5: 调用模型并获取结果
            Generation generation = new Generation();
            GenerationResult result = generation.call(generationParam);

            // 步骤 6: 解析并记录结果
            String responseContent = result.getOutput().getChoices().get(0).getMessage().getContent();
            log.info("调用阿里大模型成功, RequestId: {}, Response: {}", result.getRequestId(), responseContent);

            // 步骤 7: 将模型的回复也添加到会话历史中，以便下次调用时作为上下文
            messageList.add(Message.builder()
                    .role(Role.ASSISTANT.getValue())
                    .content(responseContent)
                    .build());

            return responseContent;

        } catch (NoApiKeyException | InputRequiredException e) {
            log.error("调用阿里大模型失败：API Key 或输入参数不正确。", e);
            return "模型服务配置异常，请联系管理员。";
        } catch (Exception e) {
            log.error("调用阿里大模型时发生未知错误, callUuid: {}", callUuid, e);
            return ""; // 返回空字符串或错误提示
        }
    }

}
