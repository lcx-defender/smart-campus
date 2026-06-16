package com.lcx.campus.service.impl;

import com.alibaba.fastjson2.JSON;
import com.lcx.campus.constant.RedisConstants;
import com.lcx.campus.domain.dto.LoginUser;
import com.lcx.campus.domain.query.UserOnlineQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.UserOnline;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.service.IUserOnlineService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 在线用户服务实现。
 */
@Service
public class UserOnlineServiceImpl implements IUserOnlineService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public PageVo<UserOnline> getUserOnlinePage(UserOnlineQuery query) {
        String tokenKey = RedisConstants.LOGIN_KEY + "*";
        Set<String> keys = stringRedisTemplate.keys(tokenKey);
        List<UserOnline> onlineUsers = new ArrayList<>();
        if (keys != null) {
            for (String key : keys) {
                String jsonStr = stringRedisTemplate.opsForValue().get(key);
                LoginUser loginUser = JSON.parseObject(jsonStr, LoginUser.class);
                if (query.getUserId() != null && !query.getUserId().equals(loginUser.getUser().getUserId())) {
                    continue;
                }
                if (query.getLoginLocation() != null && !query.getLoginLocation().equals(loginUser.getLoginLocation())) {
                    continue;
                }
                onlineUsers.add(convertToUserOnline(loginUser));
            }
        }
        return buildPageVo(query, onlineUsers);
    }

    @Override
    public boolean forceLogout(String tokenId) {
        Boolean isSuccess = stringRedisTemplate.delete(RedisConstants.LOGIN_KEY + tokenId);
        if (!Boolean.TRUE.equals(isSuccess)) {
            throw new DataOperationException("强制退出失败");
        }
        return true;
    }

    private PageVo<UserOnline> buildPageVo(UserOnlineQuery query, List<UserOnline> onlineUsers) {
        PageVo<UserOnline> pageVo = new PageVo<>();
        int pageNo = query.getPageNo();
        int pageSize = query.getPageSize();
        int total = onlineUsers.size();
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        pageVo.setTotal((long) total);
        pageVo.setPages((long) Math.ceil((double) total / pageSize));
        if (startIndex >= total) {
            pageVo.setList(List.of());
            return pageVo;
        }
        pageVo.setList(onlineUsers.subList(startIndex, endIndex));
        return pageVo;
    }

    private UserOnline convertToUserOnline(LoginUser loginUser) {
        UserOnline userOnline = new UserOnline();
        userOnline.setTokenId(loginUser.getTokenUUID());
        userOnline.setUserId(loginUser.getUser().getUserId());
        userOnline.setIpaddr(loginUser.getIpAddress());
        userOnline.setLoginLocation(loginUser.getLoginLocation());
        userOnline.setBrowser(loginUser.getBrowser());
        userOnline.setOs(loginUser.getOs());
        userOnline.setLoginTime(loginUser.getLoginTime());
        return userOnline;
    }
}
