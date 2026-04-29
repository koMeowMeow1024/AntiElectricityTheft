package com.ruoyi.web.controller.antitheft;

import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.service.IUserInfoService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 被监测用电用户信息管理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/antitheft/user")
public class UserInfoController extends BaseController {
    @Autowired
    private IUserInfoService userInfoService;

    /**
     * 查询用户列表
     */
    @PreAuthorize("@ss.hasPermi('antitheft:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(UserInfo userInfo) {
        startPage();
        List<UserInfo> list = userInfoService.selectUserInfoList(userInfo);
        return getDataTable(list);
    }

    /**
     * 根据ID查询用户详情
     */
    @PreAuthorize("@ss.hasPermi('antitheft:user:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(userInfoService.selectUserInfoById(id));
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasPermi('antitheft:user:add')")
    @Log(title = "监测用户", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UserInfo userInfo) {
        if (!userInfoService.checkUserNoUnique(userInfo)) {
            return error("新增用户失败，用户编号已存在");
        }
        userInfo.setCreateBy(getUsername());
        return toAjax(userInfoService.insertUserInfo(userInfo));
    }

    /**
     * 修改用户
     */
    @PreAuthorize("@ss.hasPermi('antitheft:user:edit')")
    @Log(title = "监测用户", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UserInfo userInfo) {
        if (!userInfoService.checkUserNoUnique(userInfo)) {
            return error("修改用户失败，用户编号已存在");
        }
        userInfo.setUpdateBy(getUsername());
        return toAjax(userInfoService.updateUserInfo(userInfo));
    }

    /**
     * 批量删除用户
     */
    @PreAuthorize("@ss.hasPermi('antitheft:user:remove')")
    @Log(title = "监测用户", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(userInfoService.deleteUserInfoByIds(ids));
    }
}
