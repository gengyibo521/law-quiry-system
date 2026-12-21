package com.gengyibo.lawsystem.service;


import com.gengyibo.lawsystem.entity.AIEntity.LawyerSystemPrompt;
import com.gengyibo.lawsystem.mapper.LawyerSystemPromptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LawyerSystemPromptService {

    @Autowired
    private LawyerSystemPromptMapper promptMapper;

    // 系统默认提示词（兜底）
    private static final String DEFAULT_SYSTEM_PROMPT = 
        "你是专业的法律咨询助手，回答简洁、严谨、合法，仅基于提供的法律文档回答问题...";

    /**
     * 保存/更新律师自定义提示词
     */
    public void savePrompt(String lawyerId, String customPrompt) {
        LawyerSystemPrompt prompt = new LawyerSystemPrompt();
        prompt.setLawyerId(lawyerId);
        prompt.setSystemPrompt(customPrompt);
        prompt.setIsDefault(false);
        prompt.setIsDeleted(false);
        promptMapper.insertOrUpdate(prompt);
    }

    /**
     * 获取当前律师最终使用的提示词
     * 自定义存在 → 用自定义
     * 不存在 → 用默认
     */
    public String getEffectivePrompt(String lawyerId) {
        LawyerSystemPrompt prompt = promptMapper.selectByLawyerId(lawyerId);
        if (prompt != null && !prompt.getIsDefault()) {
            return prompt.getSystemPrompt();
        }
        return DEFAULT_SYSTEM_PROMPT;
    }

    /**
     * 恢复为系统默认提示词
     */
    public void resetToDefault(String lawyerId) {
        LawyerSystemPrompt prompt = new LawyerSystemPrompt();
        prompt.setLawyerId(lawyerId);
        prompt.setIsDefault(true);
        prompt.setIsDeleted(false);
        prompt.setSystemPrompt(DEFAULT_SYSTEM_PROMPT);
        promptMapper.insertOrUpdate(prompt);
    }

    /**
     * 判断是否存在自定义提示词
     */
    public Boolean hasCustomPrompt(String lawyerId) {
        return promptMapper.selectByLawyerId(lawyerId) != null;
    }

    /**
     * 删除提示词
     */
    public void deletePrompt(String lawyerId) {
        promptMapper.deleteById(lawyerId);
    }
}
