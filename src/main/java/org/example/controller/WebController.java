package org.example.controller;

import org.example.dto.ChatRequest;
import org.example.dto.ChatResponse;
import org.example.dto.ConfigurationRequest;
import org.example.dto.UiState;
import org.example.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;

/**
 * @author hull
 * @since 2025/9/25 10:28
 */
@Controller
public class WebController {

    private final ChatService chatService;

    public WebController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/")
    public String index(Model model) {
        UiState initialState = chatService.getCurrentUiState();
        model.addAttribute("initialState", initialState);
        return "index";
    }

    @PostMapping("/api/chat")
    @ResponseBody
    public ResponseEntity<?> handleChat(@RequestBody ChatRequest chatRequest) {
        try {
            String llmReply = chatService.processUserMessage(chatRequest.getMessage());
            UiState updatedState = chatService.getCurrentUiState();
            return ResponseEntity.ok(new ChatResponse(llmReply, updatedState));
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("调用 LLM API 时出错: " + e.getMessage());
        }
    }

    // 新增的 API 接口
    @PostMapping("/api/reset")
    @ResponseBody
    public ResponseEntity<UiState> resetState() {
        chatService.resetProcesses();
        UiState resetState = chatService.getCurrentUiState();
        return ResponseEntity.ok(resetState);
    }

    @PostMapping("/api/configure")
    @ResponseBody
    public ResponseEntity<UiState> configureWorkflow(@RequestBody ConfigurationRequest config) {
        chatService.updateWorkflow(config.getProcesses(), config.getPersonaTemplate());
        // 返回更新并重置后的状态
        return ResponseEntity.ok(chatService.getCurrentUiState());
    }
}
