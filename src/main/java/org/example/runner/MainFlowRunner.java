package org.example.runner;

import org.example.component.ProcessManager;
import org.example.service.LLMService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

/**
 * @author hull
 * @since 2025/9/17 11:35
 */
@Component
public class MainFlowRunner implements CommandLineRunner {

    private final ProcessManager processManager;
    private final LLMService llmService;

    // 通过构造函数自动注入需要的组件和服务
    public MainFlowRunner(ProcessManager processManager, LLMService llmService) {
        this.processManager = processManager;
        this.llmService = llmService;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("--- LLM 流程编排器已启动 ---");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            processManager.printStatus();
            List<String> unfinished = processManager.getUnfinishedProcesses();

            if (unfinished.isEmpty()) {
                System.out.println("🎉 恭喜！所有流程均已完成！程序结束。");
                break;
            }

            // 动态构建人设
            String persona = llmService.buildPersona(unfinished);
            System.out.println("🤖 当前人设: " + persona);

            // 获取用户指令
            System.out.print(">>> 请输入你的指令 (输入 '退出' 来结束程序): ");
            String userInput = scanner.nextLine();
            if ("退出".equalsIgnoreCase(userInput.trim())) {
                System.out.println("程序已退出。");
                break;
            }

            // 调用大模型
            try {
                System.out.println("... 正在调用大模型API，请稍候 ...");
                String llmResponse = llmService.callChatAPI(persona, userInput);
                System.out.println("💬 大模型回复: " + llmResponse);

                // 解析回复并更新流程状态
                // 这是一个简化的解析逻辑，只要回复中包含特定短语就认为完成了
                for (String process : processManager.getAllProcesses()) {
                    if (llmResponse.contains("我已完成流程" + process)) {
                        processManager.completeProcess(process);
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ 调用API时发生错误: " + e.getMessage());
                // 在这里可以选择是否中断程序，或者只是提示错误并继续
            }
        }
        scanner.close();
    }
}
