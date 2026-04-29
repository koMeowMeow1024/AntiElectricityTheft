package com.ruoyi.antitheft.service;

import com.ruoyi.antitheft.domain.UserInfo;

import java.util.List;

/**
 * 被监测用电用户信息 Service 接口
 *
 * @author ruoyi
 */
public interface IUserInfoService {
    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户信息
     */
    UserInfo selectUserInfoById(Long id);

    /**
     * 查询用户列表
     *
     * @param userInfo 查询条件
     * @return 用户列表
     */
    List<UserInfo> selectUserInfoList(UserInfo userInfo);

    /**
     * 新增用户
     *
     * @param userInfo 用户信息
     * @return 影响行数
     */
    int insertUserInfo(UserInfo userInfo);

    /**
     * 修改用户
     *
     * @param userInfo 用户信息
     * @return 影响行数
     */
    int updateUserInfo(UserInfo userInfo);

    /**
     * 批量删除用户
     *
     * @param ids 用户 ID 数组
     * @return 影响行数
     */
    int deleteUserInfoByIds(Long[] ids);

    /**
     * 校验用户编号是否唯一
     *
     * @param userInfo 用户信息
     * @return `true` 表示唯一，`false` 表示不唯一
     */
    boolean checkUserNoUnique(UserInfo userInfo);
}
