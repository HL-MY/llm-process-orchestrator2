package org.example.component;

import org.example.service.WorkflowStateService;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class ProcessManager {

    public enum Status {
        PENDING, COMPLETED
    }

    private final Map<String, Status> processStatus = new ConcurrentHashMap<>();
    private final WorkflowStateService workflowStateService;

    public ProcessManager(WorkflowStateService workflowStateService) {
        this.workflowStateService = workflowStateService;
    }

    @PostConstruct
    public void init() {
        // 使用来自状态服务的初始流程列表
        updateProcesses(workflowStateService.getCurrentProcesses());
    }

    public void updateProcesses(List<String> newProcesses) {
        processStatus.clear();
        if (newProcesses != null) {
            newProcesses.forEach(p -> processStatus.put(p, Status.PENDING));
        }
        System.out.println("ProcessManager 已更新流程: " + newProcesses);
    }

    public void completeProcess(String processName) {
        if (processStatus.containsKey(processName)) {
            processStatus.put(processName, Status.COMPLETED);
            System.out.println("✅ 流程 '" + processName + "' 已更新为完成状态。");
        } else {
            System.out.println("⚠️ 警告：尝试更新一个不存在的流程 '" + processName + "'");
        }
    }

    public List<String> getUnfinishedProcesses() {
        return processStatus.entrySet().stream()
                .filter(entry -> entry.getValue() == Status.PENDING)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public List<String> getAllProcesses() {
        return workflowStateService.getCurrentProcesses();
    }

    public void reset() {
        updateProcesses(workflowStateService.getCurrentProcesses());
        System.out.println("🔄 所有流程状态已重置。");
    }
}