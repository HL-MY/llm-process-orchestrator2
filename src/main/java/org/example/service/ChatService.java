package org.example.service;

import org.example.component.ProcessManager;
import org.example.dto.UiState;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.LinkedHashMap; // 引入 LinkedHashMap 以保证顺序
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final LLMService llmService;
    private final ProcessManager processManager;
    private final WorkflowStateService workflowStateService;

    public ChatService(LLMService llmService, ProcessManager processManager, WorkflowStateService workflowStateService) {
        this.llmService = llmService;
        this.processManager = processManager;
        this.workflowStateService = workflowStateService;
    }

    public String processUserMessage(String userMessage) throws IOException {
        List<String> unfinished = processManager.getUnfinishedProcesses();
        if (unfinished.isEmpty()) {
            return "🎉 恭喜！所有流程均已完成！";
        }

        String personaTemplate = workflowStateService.getPersonaTemplate();
        // 在构建人设时，也使用处理过的、不带编号的流程名，让模型看得更清楚
        List<String> unfinishedSanitized = unfinished.stream()
                .map(p -> p.replaceAll("^\\d+\\.?\\s*", ""))
                .collect(Collectors.toList());
        String persona = llmService.buildPersona(personaTemplate, unfinishedSanitized);

        String llmResponse = llmService.callChatAPI(persona, userMessage);

        // --- 核心修复在这里 ---
        // 遍历所有流程进行检查
        for (String process : processManager.getAllProcesses()) {
            // 1. 清理流程名，去掉前面的 "2. " 这部分
            String sanitizedProcess = process.replaceAll("^\\d+\\.?\\s*", "");

            // 2. 用清理后的名字去检查模型的回复
            if (llmResponse.contains("我已完成流程" + sanitizedProcess)) {
                // 3. 如果匹配成功，用原始的名字（带编号的）去更新状态
                processManager.completeProcess(process);
                // 假设模型一次只完成一个任务，匹配成功后就跳出循环
                break;
            }
        }
        return llmResponse;
    }

    public UiState getCurrentUiState() {
        // --- 排序优化在这里 ---
        // 使用 LinkedHashMap::new 来保证 collector 创建的 Map 维持插入顺序
        var statuses = processManager.getAllProcesses().stream()
                .collect(Collectors.toMap(
                        p -> p,
                        p -> processManager.getUnfinishedProcesses().contains(p) ? "PENDING" : "COMPLETED",
                        (v1, v2) -> v1,
                        LinkedHashMap::new
                ));

        String personaTemplate = workflowStateService.getPersonaTemplate();
        List<String> unfinished = processManager.getUnfinishedProcesses();
        // 同样，在预览人设时也使用不带编号的流程名
        List<String> unfinishedSanitized = unfinished.stream()
                .map(p -> p.replaceAll("^\\d+\\.?\\s*", ""))
                .collect(Collectors.toList());

        String persona = llmService.buildPersona(personaTemplate, unfinishedSanitized);
        String rawTemplate = workflowStateService.getPersonaTemplate();

        return new UiState(statuses, persona, rawTemplate);
    }

    public void resetProcesses() {
        processManager.reset();
    }

    public void updateWorkflow(List<String> newProcesses, String newPersonaTemplate) {
        workflowStateService.updateWorkflow(newProcesses, newPersonaTemplate);
        processManager.updateProcesses(newProcesses);
    }
}