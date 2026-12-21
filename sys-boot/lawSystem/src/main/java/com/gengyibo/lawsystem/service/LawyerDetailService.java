package com.gengyibo.lawsystem.service;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerCancelDTO;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerQueryDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface LawyerDetailService {
    
    Result<Integer> addLawyer(LawyerDetail lawyerDetail);
    
    Result<Void> updateLawyer(Integer id, LawyerDetail lawyerDetail);
    
    Result<Void> deleteLawyer(Integer id);
    
    Result<LawyerDetail> getLawyerById(Integer id);
    
    Result<Object> getLawyerList(LawyerQueryDTO queryDTO);
    
    Result<List<LawyerDetail>> batchQueryLawyers(List<Integer> ids);

    /**
     * 注销律师身份
     * @param cancelDTO 注销请求参数
     * @return 操作结果
     */
    Result<Void> cancelLawyer(LawyerCancelDTO cancelDTO);
}
