package org.example.component;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author hull
 * @since 2025/9/17 11:34
 */
@Component
public class ProcessManager {

    public enum Status {
        PENDING, COMPLETED
    }

    private final Map<String, Status> processStatus = new ConcurrentHashMap<>();
    // 你可以在这里定义你的流程
    private final List<String> allProcesses = Arrays.asList("数据清洗", "模型训练", "参数调优", "部署上线");

    public ProcessManager() {
        // 初始化所有流程为待办状态
        allProcesses.forEach(p -> processStatus.put(p, Status.PENDING));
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

    public void printStatus() {
        System.out.println("\n========== 当前流程状态 ==========");
        processStatus.forEach((process, status) ->
                System.out.println("  流程: " + String.format("%-6s", process) + " | 状态: " + status)
        );
        System.out.println("=================================\n");
    }

    public List<String> getAllProcesses() {
        return allProcesses;
    }
}
