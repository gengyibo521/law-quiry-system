package com.gengyibo.lawsystem.service;



import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.firstPage.UserConsultApplyDto;
import com.gengyibo.lawsystem.dto.lawerDto.GetAppliesByDTO;
import com.gengyibo.lawsystem.entity.humanEntity.UserConsultApply;

import java.util.List;


public interface UserConsultApplyService {
    /**
     * 提交新的咨询申请
     */
    Result<Long> submitApply(UserConsultApplyDto apply);

    /**
     * 根据ID查询咨询申请详情
     */
    Result<UserConsultApplyDto> getApplyDetail(Long id);

    /**
     * 根据用户ID查询咨询申请列表
     */
    Result<java.util.List<UserConsultApplyDto>> getAppliesByUserId(Long userId,Boolean isPublic);

    /**
     * 根据律师ID查询咨询申请列表
     */
    Result<java.util.List<UserConsultApplyDto>> getAppliesByDto(GetAppliesByDTO dto);

    /**
     * 律师回复咨询申请
     */
    Result<Void> respondApply(Long id, String responseContent);

    /**
     * 更新问题解决状态
     */
    Result<Void> updateResolvedStatus(Long id, Integer isResolved);

    /**
     * 获取所有公共咨询申请列表（支持分页）
     */
    Result<List<UserConsultApplyDto>> getPublicApplies(Integer pageNum, Integer pageSize);

    /**
     * 修改咨询申请
     */
    Result<Void> updateApply(UserConsultApplyDto apply);

    /**
     * 根据ID删除咨询申请
     */
    Result<Void> deleteApply(Long id);

    /**
     * 拒绝咨询申请
     */
    Result<String> rejectApply(UserConsultApplyDto apply);

    /**
     * 取消咨询申请
     */
    Result<String> cancelApply(Long id);
    /**
     * 根据律师ID查询咨询申请列表
     */
    Result<List<UserConsultApplyDto>> getAppliesByLawyerId(Integer lawyerId);



}
