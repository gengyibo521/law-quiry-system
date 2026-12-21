package com.gengyibo.lawsystem.service;

import com.gengyibo.lawsystem.dto.firstPage.LawyerCasesDto;
import java.util.List;

/**
 * 律师案例业务接口
 */
public interface LawyerCasesService {

    /**
     * 获取律师案例列表（支持分页和搜索）
     * @param lawyerCasesDto 查询参数
     * @return 律师案例列表
     */
    List<LawyerCasesDto> getLawyerCasesList(LawyerCasesDto lawyerCasesDto);

    /**
     * 新增律师案例
     * @param lawyerCasesDto 律师案例数据
     */
    void addLawyerCase(LawyerCasesDto lawyerCasesDto);

    /**
     * 修改律师案例
     * @param lawyerCasesDto 律师案例数据
     */
    void updateLawyerCase(LawyerCasesDto lawyerCasesDto);

    /**
     * 根据ID获取律师案例详情
     * @param id 案例ID
     * @return 律师案例详情
     */
    LawyerCasesDto getLawyerCaseById(Long id);

    /**
     * 删除律师案例
     * @param id 案例ID
     */
    void deleteLawyerCase(Long id);
}
