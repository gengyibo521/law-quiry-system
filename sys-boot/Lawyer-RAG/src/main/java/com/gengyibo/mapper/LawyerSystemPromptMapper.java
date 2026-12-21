package com.gengyibo.mapper;

import com.gengyibo.entity.LawyerSystemPrompt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
public interface LawyerSystemPromptMapper {
    // 查询律师当前有效提示词
    LawyerSystemPrompt selectByLawyerId(@Param("lawyerId") String lawyerId);

    // 插入/更新提示词
    int insertOrUpdate(LawyerSystemPrompt prompt);
}
