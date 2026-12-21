package com.gengyibo.lawsystem.service;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerExperienceCreateDTO;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerExperienceDTO;

import java.util.List;

public interface LawyerExperienceService {

    Result<Integer> createExperience(LawyerExperienceCreateDTO createDTO);
    Result<List<LawyerExperienceDTO>> getExperiencesByLawyerId(Integer lawyerId);

    /*
    * 删除
     */
    Result<Void> deleteExperience(Integer id);

    /*
    * 修改
     */
    Result<Object> updateExperience(Integer id, LawyerExperienceCreateDTO createDTO);


    /**
     * 根据律师 ID 批量删除经历
     * @param lawyerId 律师 ID
     * @return 操作结果
     */
    Result<Void> deleteExperiencesByLawyerId(Integer lawyerId);
}
