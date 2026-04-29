package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.mapper.UserInfoMapper;
import com.ruoyi.antitheft.service.IUserInfoService;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 被监测用电用户信息 Service 实现
 *
 * @author ruoyi
 */
@Service
public class UserInfoServiceImpl implements IUserInfoService {
    @Autowired
    private UserInfoMapper userInfoMapper;

    @Override
    public UserInfo selectUserInfoById(Long id) {
        return userInfoMapper.selectUserInfoById(id);
    }

    @Override
    public List<UserInfo> selectUserInfoList(UserInfo userInfo) {
        return userInfoMapper.selectUserInfoList(userInfo);
    }

    @Override
    public int insertUserInfo(UserInfo userInfo) {
        return userInfoMapper.insertUserInfo(userInfo);
    }

    @Override
    public int updateUserInfo(UserInfo userInfo) {
        return userInfoMapper.updateUserInfo(userInfo);
    }

    @Override
    public int deleteUserInfoByIds(Long[] ids) {
        return userInfoMapper.deleteUserInfoByIds(ids);
    }

    @Override
    public boolean checkUserNoUnique(UserInfo userInfo) {
        Long id = StringUtils.isNull(userInfo.getId()) ? -1L : userInfo.getId();
        UserInfo dbUser = userInfoMapper.selectUserInfoByUserNo(userInfo.getUserNo());
        // 新增时要求不存在同编号用户；编辑时允许命中当前记录自身。
        return StringUtils.isNull(dbUser) || dbUser.getId().longValue() == id.longValue();
    }
}
