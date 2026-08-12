package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.po.LoginInfo;
import com.lcx.campus.domain.query.LoginInfoQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.mapper.LoginInfoMapper;
import com.lcx.campus.service.ILoginInfoService;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 系统登录记录服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class LoginInfoServiceImpl extends ServiceImpl<LoginInfoMapper, LoginInfo> implements ILoginInfoService {

    @Resource
    private LoginInfoMapper loginInfoMapper;

    @Override
    public boolean insertLoginInfo(LoginInfo loginInfo) {
        return save(loginInfo);
    }

    @Override
    public boolean deleteLoginInfo(Long[] infoIds) {
        boolean isSuccess = removeByIds(Arrays.asList(infoIds));
        if (!isSuccess) {
            throw new DataOperationException("删除登录记录失败，请检查登录记录 ID 是否正确或记录是否存在");
        }
        return true;
    }

    @Override
    public boolean deleteLoginInfoBatch(List<Long> infoIds) {
        boolean isSuccess = removeByIds(infoIds);
        if (!isSuccess) {
            throw new DataOperationException("批量删除登录记录失败，请检查登录记录 ID 是否正确或记录是否存在");
        }
        return true;
    }

    @Override
    public PageVo<LoginInfo> getLoginInfoList(LoginInfoQuery query) {
        Page<LoginInfo> queryPage = query.toMpPage();
        Page<LoginInfo> resPage = lambdaQuery()
                .eq(StringUtils.hasText(query.getUserName()), LoginInfo::getUserId, query.getUserName())
                .like(StringUtils.hasText(query.getIpaddr()), LoginInfo::getLoginIp, query.getIpaddr())
                .like(StringUtils.hasText(query.getLoginLocation()), LoginInfo::getLoginLocation, query.getLoginLocation())
                .like(StringUtils.hasText(query.getBrowser()), LoginInfo::getBrowser, query.getBrowser())
                .like(StringUtils.hasText(query.getOs()), LoginInfo::getOs, query.getOs())
                .eq(StringUtils.hasText(query.getStatus()), LoginInfo::getLoginStatus, query.getStatus())
                .orderByDesc(LoginInfo::getLoginTime, LoginInfo::getInfoId)
                .page(queryPage);
        return PageVo.of(resPage);
    }

    @Override
    public void clearLoginInfo() {
        loginInfoMapper.clearAll();
    }
}
