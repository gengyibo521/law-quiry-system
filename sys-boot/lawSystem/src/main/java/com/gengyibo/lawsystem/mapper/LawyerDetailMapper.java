package com.gengyibo.lawsystem.mapper;

import com.gengyibo.lawsystem.dto.lawerDto.LawyerQueryDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LawyerDetailMapper {
    
    int insert(LawyerDetail lawyerDetail);
    
    int updateById(LawyerDetail lawyerDetail);
    
    int deleteById(@Param("id") Integer id);
    
    LawyerDetail selectById(@Param("id") Integer id);
    
    LawyerDetail selectByIdCard(@Param("lawyerIdCard") String lawyerIdCard);
    
    LawyerDetail selectByIdAndIdCard(@Param("id") Integer id, @Param("lawyerIdCard") String lawyerIdCard);
    
    List<LawyerDetail> selectList(LawyerQueryDTO queryDTO);
    
    int selectCount(LawyerQueryDTO queryDTO);
    
    List<LawyerDetail> selectBatchIds(@Param("ids") List<Integer> ids);
}
