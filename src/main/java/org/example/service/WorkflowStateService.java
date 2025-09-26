package org.example.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author hull
 * @since 2025/9/25 14:00
 */
@Service
public class WorkflowStateService {

    // 默认的流程和人设模板
    private List<String> currentProcesses = new ArrayList<>(Arrays.asList("数据清洗", "模型训练", "参数调优", "部署上线"));
    private String personaTemplate = "你是一个项目流程助手。你的任务是根据用户的指令推进流程。当前还剩下以下流程未完成：{tasks}。" +
            "当你完成某个流程后，你的回答必须包含'我已完成流程[流程名]'这个短语，例如：'好的，我已完成流程数据清洗'。";

    public List<String> getCurrentProcesses() {
        return currentProcesses;
    }

    public String getPersonaTemplate() {
        return personaTemplate;
    }

    public void updateWorkflow(List<String> newProcesses, String newPersonaTemplate) {
        this.currentProcesses = new ArrayList<>(newProcesses);
        if (newPersonaTemplate != null && !newPersonaTemplate.trim().isEmpty()) {
            this.personaTemplate = newPersonaTemplate;
        }
        System.out.println("工作流已更新。新流程: " + newProcesses);
    }
}
