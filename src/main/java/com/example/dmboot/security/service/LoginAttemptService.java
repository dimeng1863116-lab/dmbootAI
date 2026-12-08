package com.example.dmboot.security.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 登录失败计数（按用户名，内存存放，重启清零）。
 * 同一个用户名连续失败满 5 次后，登录必须附带验证码；登录成功后清零。
 * 只加验证码、不锁账号，避免正常用户被恶意锁死。
 */
@Service
public class LoginAttemptService {

    /** 触发验证码的连续失败次数 */
    public static final int MAX_FAILURES = 5;

    private final Map<String, AtomicInteger> failures = new ConcurrentHashMap<>();

    public boolean isCaptchaRequired(String username) {
        if (username == null) {
            return false;
        }
        AtomicInteger count = failures.get(username);
        return count != null && count.get() >= MAX_FAILURES;
    }

    public void recordFailure(String username) {
        if (username == null) {
            return;
        }
        failures.computeIfAbsent(username, k -> new AtomicInteger(0)).incrementAndGet();
    }

    public void reset(String username) {
        if (username != null) {
            failures.remove(username);
        }
    }
}
