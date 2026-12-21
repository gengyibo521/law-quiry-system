package com.gengyibo.lawsystem.mapper;

import com.gengyibo.lawsystem.dto.user.UpdateUserDTO;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    /**
     * 根据账号和密码查询用户信息
     * @param account
     * @param password
     * @return
     */
    @Select("select * from sys_user_info where account = #{account} and password = #{password}")
    SysUserInfo getUserInfoByAccount(String account, String password);
    /**
     * 根据用户 ID 查询用户信息
     * @param id 用户 ID
     * @return 用户信息
     */
    @Select("select * from sys_user_info where id = #{id}")
    SysUserInfo getUserInfoById(@Param("id") Long id);
    /**
     * 根据手机号查询用户信息
     * @param phone 手机号
     * @return 用户信息
     */
    @Select("select * from sys_user_info where phone = #{phone}")
    SysUserInfo getUserInfoByPhone(@Param("phone") String phone);

    /**
     * 插入用户信息
     * @param sysUserInfo 用户信息
     * @return 影响行数
     */
    int insertUserInfo(SysUserInfo sysUserInfo);

    /**
     * 动态更新用户信息
     * @param updateUserDTO 更新信息
     * @return 影响行数
     */
    int updateUserInfo(UpdateUserDTO updateUserDTO);

    /**
     * 根据账号查询用户信息（不包含密码验证）
     * @param account 账号
     * @return 用户信息
     */
    @Select("select * from sys_user_info where account = #{account}")
    SysUserInfo getUserByAccount(@Param("account") String account);

    /**
     * 根据律师详情 ID 反查用户信息
     * @param lawyerDetailId 律师详情表 ID
     * @return 用户信息
     */
    @Select("select * from sys_user_info where lawyer_id = #{lawyerDetailId}")
    SysUserInfo getUserByLawyerDetailId(@Param("lawyerDetailId") Long lawyerDetailId);
}
