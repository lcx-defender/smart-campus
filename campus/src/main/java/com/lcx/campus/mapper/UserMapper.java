package com.lcx.campus.mapper;

import com.lcx.campus.domain.po.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 用户信息表 Mapper 接口
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface UserMapper extends BaseMapper<User> {

    String USER_COLUMNS = """
            user_id, nickname, identity, email, phone, sex, avatar, password, user_status,
            login_ip, login_location, create_by, create_time, update_by, update_time, remark
            """;

    /**
     * 根据用户名查询用户
     * @param username 身份证号、手机号、邮箱
     * @return 用户信息
     */
    @Select("select " + USER_COLUMNS + " from sys_user where identity = #{username} or phone = #{username} or email = #{username}")
    User selectUserByUserName(String username);


    User selectUserByStudentId(String studentId);
}
