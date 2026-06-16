package com.lcx.campus.service;

import com.lcx.campus.domain.query.UserOnlineQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.UserOnline;

/**
 * 在线用户服务。
 *
 * @author 刘传星
 * @since 2025-05-14
 */
public interface IUserOnlineService {

    /**
     * 获取在线用户分页列表。
     *
     * @param userOnline 查询条件
     * @return 在线用户分页结果
     */
    PageVo<UserOnline> getUserOnlinePage(UserOnlineQuery query);

    /**
     * 强制退出用户。
     *
     * @param tokenId 登录令牌 ID
     * @return 是否退出成功
     */
    boolean forceLogout(String tokenId);
}
