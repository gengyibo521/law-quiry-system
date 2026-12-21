package com.gengyibo.lawsystem.service;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.application.LawyerApplicationCreateDTO;
import com.gengyibo.lawsystem.dto.application.LawyerApplicationRecordDTO;
import com.gengyibo.lawsystem.entity.Application.LawyerApplication;

import java.util.List;

public interface LawyerApplicationService {
    
    Result<Long> submitApplication(LawyerApplicationCreateDTO createDTO);
    
    Result<List<LawyerApplicationRecordDTO>> getApplicationRecords(Long userId);
    
    Result<LawyerApplication> getApplicationDetail(Long applicationId);
    
    Result<Void> editApplication(LawyerApplicationCreateDTO createDTO);
    /**
     * 用户接受律师资格（状态从"已通过"变为"已接受"）
     * @param userId 用户 ID
     * @return 操作结果
     */
    Result<String> acceptLawyerQualification(Long userId);

    /**
     * 用户取消律师申请（状态变为"已取消"）
     * @param userId 用户 ID
     * @return 操作结果
     */
    Result<String> cancelApplication(Long userId);




}
