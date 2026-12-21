package com.gengyibo.lawsystem.service;

import com.gengyibo.lawsystem.dto.regist.RegisterDTO;
import com.gengyibo.lawsystem.dto.user.UpdateUserDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LoginInfo;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;

public interface UserService {
    LawyerDetail getLawyerById(Integer id);

    /**
     * 用户登录
     * @param account
     * @param password
     */
    LoginInfo login(String account, String password);

    /**
     * 根据用户 ID 查询用户信息
     * @param id 用户 ID
     * @return 用户信息
     */
    SysUserInfo getUserInfoById(Long id);

    /**
     * 发送短信验证码（模拟）
     * @param phone 手机号
     * @return 返回生成的验证码（模拟用）
     */
    String sendSmsCode(String phone);
    /**
     * 根据手机号查询用户信息
     * @param phone 手机号
     * @return 用户信息
     */
    SysUserInfo getUserInfoByPhone(String phone);
    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 登录信息
     */
    LoginInfo register(RegisterDTO registerDTO);


    /**
     * 更新用户信息
     * @param updateUserDTO 更新信息
     * @return 是否成功
     */
    boolean updateUser(UpdateUserDTO updateUserDTO);


}
