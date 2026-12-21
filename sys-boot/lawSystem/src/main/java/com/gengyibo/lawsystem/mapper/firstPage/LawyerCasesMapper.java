package com.gengyibo.lawsystem.mapper.firstPage;


import com.gengyibo.lawsystem.dto.firstPage.LawyerCasesDto;
import com.gengyibo.lawsystem.entity.firstPage.LawyerCases;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface LawyerCasesMapper {

    /**
     * 查询所有律师案例
     */
    List<LawyerCases> selectAll();

    /**
     * 根据ID查询律师案例
     */
    LawyerCases selectById(Long id);

    /**
     * 插入律师案例
     */
    int insert(LawyerCases lawyerCases);

    /**
     * 更新律师案例
     */
    int update(LawyerCases lawyerCases);

    /**
     * 删除律师案例
     */
    int deleteById(Long id);

    /**
     * 根据条件查询律师案例
     * @param lawyerCasesDto 查询条件
     * @return 律师案例列表
     */
    List<LawyerCases> selectByCondition(LawyerCasesDto lawyerCasesDto);
}
