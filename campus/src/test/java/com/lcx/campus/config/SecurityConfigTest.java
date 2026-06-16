package com.lcx.campus.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


class SecurityConfigTest {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    public void testPasswordEncoder() {
        String password = "admin123456";
        String encode = passwordEncoder.encode(password);
        System.out.println(encode);
    }

    @Test
    public void testEquals() {
        String pwd = "$2a$10$SGoPUqmcd56FzbzsjYScCOMlPsnA1.4L0rjxl3GQpCZLid9yOmiKi";
        boolean isOk = passwordEncoder.matches("admin123456", pwd);
        System.out.println(isOk);
    }
}
