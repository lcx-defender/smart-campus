package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.LoginInfo;
import com.lcx.campus.domain.query.LoginInfoQuery;
import com.lcx.campus.domain.vo.PageVo;

import java.util.List;

/**
 * 系统登录记录服务。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface ILoginInfoService extends IService<LoginInfo> {

    boolean insertLoginInfo(LoginInfo loginInfo);

    boolean deleteLoginInfo(Long[] infoIds);

    boolean deleteLoginInfoBatch(List<Long> infoIds);

    PageVo<LoginInfo> getLoginInfoList(LoginInfoQuery query);

    void clearLoginInfo();
}
