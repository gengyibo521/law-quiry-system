package com.gengyibo.lawsystem.mapper;

import com.gengyibo.lawsystem.dto.lawerDto.GetAppliesByDTO;
import com.gengyibo.lawsystem.entity.humanEntity.UserConsultApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserConsultApplyMapper {
    /**
     * 插入新的咨询申请
     */
    int insert(UserConsultApply apply);

    /**
     * 根据ID查询咨询申请
     */
    UserConsultApply selectById(@Param("id") Long id);

    /**
     * 根据用户ID查询咨询申请列表
     */
    List<UserConsultApply> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据律师条件查询咨询申请列表
     */
    List<UserConsultApply> selectByDto(GetAppliesByDTO getAppliesByDTO);

    /**
     * 查询公开的咨询申请列表
     */
    List<UserConsultApply> selectPublicApplies();

    /**
     * 更新咨询申请（主要用于更新回复内容、状态等）
     */
    int update(UserConsultApply apply);

    /**
     * 删除咨询申请
     */
    int deleteById(@Param("id") Long id);

    /**
     * 查询所有咨询申请（仅用于查询自己的咨询申请）
     */
    List<UserConsultApply> selectAllApplies(Long userId);

    /**
     * 拒绝咨询申请
     */
    int updateReject(UserConsultApply userConsultApply);
    /**
     * 根据律师ID查询咨询申请列表
     */
    List<UserConsultApply> selectByLawyerId(Integer lawyerId);

    /**
     * 根据条件查询咨询的个数
     */
    int selectByCount(GetAppliesByDTO getAppliesByDTO);
    /**
     * 根据用户id查询关注的律师数量
     */
    int selectLawyerCountByUserId(Integer userId);
}
