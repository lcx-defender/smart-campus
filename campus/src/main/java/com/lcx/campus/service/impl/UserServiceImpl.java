package com.lcx.campus.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.Constants;
import com.lcx.campus.domain.dto.LoginBody;
import com.lcx.campus.domain.dto.LoginUser;
import com.lcx.campus.domain.dto.PasswordBody;
import com.lcx.campus.domain.po.Role;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.domain.query.UserQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.UserRolesVo;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.exception.auth.CaptchaExpiredException;
import com.lcx.campus.exception.auth.WrongCaptchaCodeException;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.exception.common.InvalidRequestException;
import com.lcx.campus.mapper.IdentityRoleMapper;
import com.lcx.campus.mapper.RoleMapper;
import com.lcx.campus.mapper.UserIdentityMapper;
import com.lcx.campus.mapper.UserMapper;
import com.lcx.campus.service.IUserIdentityService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.AddressUtils;
import com.lcx.campus.utils.AsyncFactory;
import com.lcx.campus.utils.AsyncManager;
import com.lcx.campus.utils.IpUtils;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.lcx.campus.constant.Constants.LOGIN_SUCCESS;
import static com.lcx.campus.constant.RedisConstants.CAPTCHA_CODE_KEY;
import static com.lcx.campus.constant.UserConstants.DEFAULT_AVATAR;
import static com.lcx.campus.constant.UserConstants.SYS_USER;

/**
 * 用户服务实现。
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private static final int RANDOM_NICKNAME_SUFFIX_LENGTH = 8;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserDetailsService userDetailsService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private JwtTokenServiceImpl jwtTokenService;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private IdentityRoleMapper identityRoleMapper;

    @Resource
    private UserIdentityMapper userIdentityMapper;

    @Resource
    private IUserIdentityService userIdentityService;

    @Override
    public User selectUserByUserName(String username) {
        return userMapper.selectUserByUserName(username);
    }

    @Override
    public String loginByUsername(LoginBody loginBody) {
        return login(loginBody);
    }

    @Override
    public String loginByStudentId(LoginBody loginBody) {
        if (StringUtils.isNull(loginBody.getStudentId()) || StringUtils.isNull(loginBody.getPassword())) {
            throw new InvalidRequestException("学号或密码不能为空");
        }
        User user = userMapper.selectUserByStudentId(loginBody.getStudentId());
        if (StringUtils.isNull(user)) {
            throw new DataNotFoundException("用户不存在");
        }
        loginBody.setUsername(user.getIdentity());
        return login(loginBody);
    }

    private String login(LoginBody loginBody) {
        LoginUser loginUser = (LoginUser) userDetailsService.loadUserByUsername(loginBody.getUsername());
        validateCaptcha(loginUser.getUserId(), loginBody.getCode(), loginBody.getUuid());
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginBody.getUsername(), loginBody.getPassword(), loginUser.getAuthorities());
        Authentication authentication = authenticationManager.authenticate(authenticationToken);
        loginUser = (LoginUser) authentication.getPrincipal();
        AsyncManager.me().execute(AsyncFactory.recordLoginInfo(loginUser.getUserId(), LOGIN_SUCCESS, "登录成功"));
        recordLoginInfo(loginUser.getUserId());
        return jwtTokenService.createToken(loginUser);
    }

    private void validateCaptcha(Long userId, String code, String uuid) {
        String key = CAPTCHA_CODE_KEY + uuid;
        String cacheCode = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isEmpty(cacheCode)) {
            AsyncManager.me().execute(AsyncFactory.recordLoginInfo(userId, Constants.LOGIN_FAIL, "验证码已过期"));
            throw new CaptchaExpiredException("验证码已过期");
        }
        stringRedisTemplate.delete(key);
        if (!code.equalsIgnoreCase(cacheCode)) {
            AsyncManager.me().execute(AsyncFactory.recordLoginInfo(userId, Constants.LOGIN_FAIL,
                    "验证码错误，应为" + cacheCode + "，提交为" + code));
            throw new WrongCaptchaCodeException("验证码错误");
        }
    }

    public void recordLoginInfo(Long userId) {
        User sysUser = new User();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(IpUtils.getIpAddr());
        sysUser.setLoginLocation(AddressUtils.getRealAddressByIP(sysUser.getLoginIp()));
        sysUser.setUpdateTime(LocalDateTime.now());
        updateUserProfile(sysUser);
    }

    @Override
    public boolean updateUserProfile(User user) {
        boolean updated = updateById(user);
        if (!updated) {
            throw new DataOperationException("更新用户信息失败");
        }
        return true;
    }

    @Override
    public User getSelfInfo() {
        Long userId = SecurityUtils.getUserId();
        if (Objects.isNull(userId)) {
            throw new DataOperationException("获取用户信息失败");
        }
        User user = userMapper.selectById(userId);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException("用户不存在");
        }
        user.setPassword("********");
        return user;
    }

    @Override
    public boolean updatePassword(PasswordBody passwordBody, HttpServletRequest request) {
        Long userId = SecurityUtils.getUserId();
        User user = userMapper.selectById(userId);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException("用户不存在");
        }
        if (!passwordEncoder.matches(passwordBody.getOldPassword(), user.getPassword())) {
            throw new InvalidRequestException("旧密码错误");
        }
        if (!passwordBody.getNewPassword().equals(passwordBody.getConfirmPassword())) {
            throw new InvalidRequestException("两次输入密码不一致");
        }
        if (passwordEncoder.matches(passwordBody.getNewPassword(), user.getPassword())) {
            throw new InvalidRequestException("新密码不能与旧密码相同");
        }
        user.setPassword(passwordEncoder.encode(passwordBody.getNewPassword()));
        if (!updateById(user)) {
            throw new DataOperationException("更新密码失败");
        }
        LoginUser loginUser = jwtTokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser)) {
            jwtTokenService.delLoginUser(loginUser.getTokenUUID());
            AsyncManager.me().execute(AsyncFactory.recordLoginInfo(userId, Constants.LOGOUT, "退出成功"));
        }
        return true;
    }

    @Override
    public boolean resetPassword(PasswordBody passwordBody) {
        User user = new User();
        user.setUserId(passwordBody.getUserId());
        user.setPassword(passwordEncoder.encode(passwordBody.getNewPassword()));
        boolean updated = updateById(user);
        if (!updated) {
            throw new DataOperationException("重置密码失败");
        }
        return true;
    }

    @Override
    public Long creatUserIfNotExist(User user) {
        User existingUser = lambdaQuery()
                .eq(User::getIdentity, user.getIdentity())
                .one();
        if (existingUser != null) {
            return existingUser.getUserId();
        }
        if (StringUtils.isEmpty(user.getAvatar())) {
            user.setAvatar(DEFAULT_AVATAR);
        }
        if (StringUtils.isEmpty(user.getNickname())) {
            user.setNickname(SYS_USER + UUID.randomUUID().toString().substring(0, RANDOM_NICKNAME_SUFFIX_LENGTH));
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        return save(user) ? user.getUserId() : null;
    }

    @Override
    public boolean updateSelfInfo(User user) {
        User currentUser = new User();
        currentUser.setUserId(SecurityUtils.getUserId());
        currentUser.setNickname(user.getNickname());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhone(user.getPhone());
        currentUser.setSex(user.getSex());
        return updateUser(currentUser);
    }

    @Override
    public boolean updateUser(User user) {
        boolean updated = updateById(user);
        if (!updated) {
            throw new DataOperationException("更新用户信息失败");
        }
        return true;
    }

    @Override
    public PageVo<User> pageUserList(UserQuery query) {
        Page<User> queryPage = query.toMpPage();
        Page<User> page = lambdaQuery()
                .like(StringUtils.hasText(query.getNickname()), User::getNickname, query.getNickname())
                .eq(StringUtils.hasText(query.getEmail()), User::getEmail, query.getEmail())
                .eq(StringUtils.hasText(query.getPhone()), User::getPhone, query.getPhone())
                .eq(StringUtils.hasText(query.getUserStatus()), User::getUserStatus, query.getUserStatus())
                .page(queryPage);
        return PageVo.of(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserRoles(UserRolesVo userRolesVo) {
        User user = userMapper.selectById(userRolesVo.getUserId());
        if (StringUtils.isNull(user)) {
            throw new DataNotFoundException("用户不存在");
        }
        UserIdentity identity = resolveTargetIdentity(userRolesVo);
        if (StringUtils.isNull(identity)) {
            throw new DataNotFoundException("用户身份不存在");
        }
        Long[] roleIds = userRolesVo.getRoleIds() == null ? new Long[0] : Arrays.stream(userRolesVo.getRoleIds())
                .distinct()
                .toArray(Long[]::new);
        if (roleIds.length == 0) {
            boolean deleted = identityRoleMapper.deleteByIdentityId(identity.getIdentityId());
            if (!deleted) {
                throw new DataOperationException("删除用户角色失败");
            }
            return true;
        }
        List<Role> roles = roleMapper.selectBatchIds(Arrays.asList(roleIds));
        if (roles.size() != roleIds.length) {
            throw new DataNotFoundException("有角色不存在");
        }
        List<Role> oldRoles = roleMapper.selectRoleByIdentityId(identity.getIdentityId());
        boolean deleted = identityRoleMapper.deleteByIdentityId(identity.getIdentityId());
        if (!deleted && !oldRoles.isEmpty()) {
            throw new DataOperationException("删除用户原有角色失败");
        }
        int rows = identityRoleMapper.insertBatch(identity.getIdentityId(), identity.getTenantId(), identity.getUserId(), Arrays.asList(roleIds));
        if (rows != roles.size()) {
            throw new DataOperationException("修改用户角色失败");
        }
        return true;
    }

    private UserIdentity resolveTargetIdentity(UserRolesVo userRolesVo) {
        if (StringUtils.isNotNull(userRolesVo.getIdentityId())) {
            return userIdentityMapper.selectById(userRolesVo.getIdentityId());
        }
        return userIdentityService.getDefaultAvailableIdentity(userRolesVo.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addUserOfAdmin(User user) {
        Long userId = creatUserIfNotExist(user);
        if (StringUtils.isNull(userId)) {
            throw new DataOperationException("管理员用户添加失败，请检查用户信息是否完整");
        }
        userIdentityService.createIdentity(userId, null, UserType.SYSTEM.getCode(), null, user.getNickname());
        return userId;
    }
}
