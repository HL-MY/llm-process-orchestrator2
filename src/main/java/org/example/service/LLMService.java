package org.example.service;

import java.io.IOException;
import java.util.List;

/**
 * @author hull
 * @since 2025/9/17 11:35
 */
public interface LLMService {

    /**
     * 调用大模型聊天API
     * @param persona 系统人设
     * @param userPrompt 用户输入
     * @return 模型的回复内容
     * @throws IOException API 调用失败时抛出异常
     */
    String callChatAPI(String persona, String userPrompt) throws IOException;

    /**
     * 根据自定义模板和未完成的流程列表，构建动态人设
     * @param personaTemplate 用户定义的人设模板，应包含 {tasks} 占位符
     * @param unfinishedProcesses 未完成的流程列表
     * @return 构建好的人设字符串
     */
    String buildPersona(String personaTemplate, List<String> unfinishedProcesses);
}
