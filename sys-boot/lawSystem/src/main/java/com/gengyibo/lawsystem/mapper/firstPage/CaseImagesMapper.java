package com.gengyibo.lawsystem.mapper.firstPage;


import com.gengyibo.lawsystem.entity.firstPage.CaseImages;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CaseImagesMapper {
    
    /**
     * 根据律师案例ID查询图片列表
     */
    List<CaseImages> selectByLawyerCasesId(@Param("lawyerCasesId") Long lawyerCasesId);
    
    /**
     * 根据法律求助ID查询图片列表
     */
    List<CaseImages> selectByLegalHelpId(@Param("legalHelpId") Long legalHelpId);
    
    /**
     * 插入图片记录
     */
    int insert(CaseImages caseImages);
    
    /**
     * 根据ID删除图片
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据律师案例ID删除所有相关图片
     */
    int deleteByLawyerCasesId(@Param("lawyerCasesId") Long lawyerCasesId);
    
    /**
     * 根据法律求助ID删除所有相关图片
     */
    int deleteByLegalHelpId(@Param("legalHelpId") Long legalHelpId);
}
