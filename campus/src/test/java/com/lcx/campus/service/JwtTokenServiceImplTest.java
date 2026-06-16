package com.lcx.campus.service;

import com.lcx.campus.service.impl.JwtTokenServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class JwtTokenServiceImplTest {

    private final JwtTokenServiceImpl jwtTokenServiceImpl = new JwtTokenServiceImpl();

    JwtTokenServiceImplTest() {
        ReflectionTestUtils.setField(jwtTokenServiceImpl, "secret", "abcdefghijklmnopqrstuvwxyz");
    }

    @Test
    void createToken() {
        Map<String, Object> claims = new ConcurrentHashMap<>();
        claims.put("username", "admin");
        String token = jwtTokenServiceImpl.createToken(claims);
        System.out.println(token);
    }

    @Test
    void parseToken() {
        Map<String, Object> claims = new ConcurrentHashMap<>();
        claims.put("username", "admin");
        String token = jwtTokenServiceImpl.createToken(claims);
        Map<String, Object> map = jwtTokenServiceImpl.parseToken(token);
        System.out.println(map);
    }
}
