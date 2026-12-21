package com.gengyibo.lawsystem.mapper;


import com.gengyibo.lawsystem.entity.AIEntity.LawyerSystemPrompt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LawyerSystemPromptMapper {
    // 查询律师当前有效提示词
    LawyerSystemPrompt selectByLawyerId(@Param("lawyerId") String lawyerId);

    // 插入/更新提示词
    int insertOrUpdate(LawyerSystemPrompt prompt);

    // 删除提示词
    int deleteById(String lawyerId);
}
