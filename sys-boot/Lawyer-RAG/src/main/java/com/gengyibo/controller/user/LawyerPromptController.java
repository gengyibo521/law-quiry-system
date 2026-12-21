package com.gengyibo.controller.user;

import com.gengyibo.commom.Result;
import com.gengyibo.service.LawyerSystemPromptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lawyer/prompt")
@Tag(name = "律师系统提示词管理")
public class LawyerPromptController {
    @Autowired
    private LawyerSystemPromptService systemPromptService;

    @PostMapping("/save")
    @Operation(summary = "保存自定义系统提示词")
    public Result<?> savePrompt(@RequestParam String lawyerId,
                                @RequestParam String systemPrompt) {
        systemPromptService.savePrompt(lawyerId, systemPrompt);
        return Result.success("保存成功");
    }

    @GetMapping("/get")
    @Operation(summary = "获取当前律师有效提示词")
    public Result<String> getPrompt(@RequestParam String lawyerId) {
        String prompt = systemPromptService.getEffectivePrompt(lawyerId);
        return Result.success(prompt);
    }

    @PostMapping("/reset")
    @Operation(summary = "恢复默认提示词")
    public Result<?> resetPrompt(@RequestParam String lawyerId) {
        systemPromptService.resetToDefault(lawyerId);
        return Result.success("已恢复默认");
    }
}

