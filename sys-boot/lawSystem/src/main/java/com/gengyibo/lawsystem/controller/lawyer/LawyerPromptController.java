package com.gengyibo.lawsystem.controller.lawyer;


import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.service.LawyerSystemPromptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lawyer/prompt")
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
    //开发一个判断是否存在自定义提示词的接口，有则返回true，无则返回false
    @GetMapping("/hasCustomPrompt")
    @Operation(summary = "判断是否存在自定义提示词")
    public Result<Boolean> hasCustomPrompt(@RequestParam String lawyerId) {
        return Result.success(systemPromptService.hasCustomPrompt(lawyerId));
    }
}

