package com.gengyibo.lawsystem.controller.user;


import com.gengyibo.lawsystem.AiService.ImageAnalysisService;
import com.gengyibo.lawsystem.AiService.SpeechToTextService;
import com.gengyibo.lawsystem.AiService.TextToSpeechService;
import com.gengyibo.lawsystem.AiService.YiboAssistantFactory;
import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.user.ImageAnalyzeDTO;
import com.gengyibo.lawsystem.entity.AIEntity.ChatForm;
import com.gengyibo.lawsystem.service.LawyerSystemPromptService;
import com.gengyibo.lawsystem.utils.SpringBeanUtil;
import com.gengyibo.lawsystem.utils.UserContext;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AISegment")
public class AiController {
    @Autowired
    private YiboAssistantFactory assistantFactory;
    @Autowired
    private LawyerSystemPromptService lawyerSystemPromptService;

    @Autowired
    private ImageAnalysisService imageAnalysisService;

    @Autowired
    private TextToSpeechService ttsService;

    @Operation(summary = "与AI律师对话（律师隔离版）")
    @PostMapping(value = "/chat", produces = "text/text_stream;charset=utf-8")
    public Flux<String> chatSegment(@RequestBody ChatForm chatForm) {
        // 1. 校验租户标识（必传）
        if (chatForm.getLawyerId() == null || chatForm.getLawyerId().isEmpty()) {
//            return Flux.just("❌ 请指定律师ID后再对话哦～");
            //设置默认律师ID = 0，即系统公共的AI律师
            chatForm.setLawyerId("0");
        }
        //获取当前登录用户的信息
        Long userId = UserContext.getUserId();
        if (userId == null) {
            log.error("当前登录用户userId为空" + userId);
            return Flux.just("❌ 请先登录哦～");
        }
        // 3. 创建专属AI助手并对话
        try {
            var assistant = assistantFactory.createAssistant(chatForm.getLawyerId());
            String systemPrompt = lawyerSystemPromptService.getEffectivePrompt(chatForm.getLawyerId());
            String systemMessage = systemPrompt + "\n" +"当前登录用户的userId为：" + userId;
            return assistant.chat(chatForm.getMemoryId(), chatForm.getMessage(), systemMessage);
        } catch (Exception e) {
            return Flux.just("❌ 对话出错啦：" + e.getMessage() + "😥");
        }
    }
    @Operation(summary = "清除聊天记录")
    @DeleteMapping("/deleteChat")
    public Result<String> clearChatMemory(@RequestParam String memoryId) {
        try {
            // 获取 ChatMemoryStore 实例
            ChatMemoryStore chatMemoryStore = SpringBeanUtil.getBean(ChatMemoryStore.class);
            // 删除聊天记忆
            chatMemoryStore.deleteMessages(memoryId);
            return Result.success("清除聊天记录成功 " + memoryId);
        } catch (Exception e) {
            return Result.error("清除聊天记录失败：" + e.getMessage());
        }
    }

    @Operation(summary = "图片解析（流式输出）")
    @PostMapping(value = "/analyze-image", produces = "text/text_stream;charset=utf-8")
    public Flux<String> analyzeImage(@RequestBody ImageAnalyzeDTO dto) {
        // 获取当前登录用户的信息
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Flux.just("❌ 请先登录哦～");
        }
        // 校验参数
        if (dto.getImageUrl() == null || dto.getImageUrl().isEmpty()) {
            return Flux.just("❌ 请提供图片URL哦～");
        }
        if (dto.getMessage() == null || dto.getMessage().isEmpty()) {
//            return Flux.just("❌ 请提供问题描述哦～");
            dto.setMessage("请分析一下这张图片的内容");
        }
        // 使用图片分析服务解析图片
        try {
            return imageAnalysisService.analyzeImage(dto.getImageUrl(), dto.getMessage());
        } catch (Exception e) {
            return Flux.just("❌ 图片解析出错啦：" + e.getMessage() + "😥");
        }
    }

    @CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.POST})
    @PostMapping("/text-to-speech")
    public ResponseEntity<byte[]> textToSpeech(@RequestParam String text) throws Exception {
        byte[] audio = ttsService.synthesize(text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/wav; charset=utf-8"));
        headers.setContentLength(audio.length);
        headers.set("Content-Disposition", "inline; filename=audio.wav");
        headers.set("Cache-Control", "no-cache");

        return new ResponseEntity<>(audio, headers, HttpStatus.OK);
    }

}
