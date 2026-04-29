package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.UserInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 被监测用电用户信息 Mapper
 *
 * @author ruoyi
 */
@Mapper
public interface UserInfoMapper {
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
     * 根据 ID 删除用户
     *
     * @param id 用户 ID
     * @return 影响行数
     */
    int deleteUserInfoById(Long id);

    /**
     * 批量删除用户
     *
     * @param ids 用户 ID 数组
     * @return 影响行数
     */
    int deleteUserInfoByIds(Long[] ids);

    /**
     * 根据用户编号查询用户
     *
     * @param userNo 用户编号
     * @return 用户信息
     */
    UserInfo selectUserInfoByUserNo(String userNo);
}
