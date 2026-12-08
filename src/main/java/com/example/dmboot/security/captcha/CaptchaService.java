package com.example.dmboot.security.captcha;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 图形验证码：4 位字符（去掉易混淆的 0/O/1/l），PNG 图片 Base64 返回。
 * 内存存放，5 分钟过期，一次性使用（校验后无论对错都删除）。
 * 登录失败 5 次后才要求验证码（见 LoginAttemptService），平时登录不受影响。
 */
@Service
public class CaptchaService {

    private static final String CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz";
    private static final int CODE_LEN = 4;
    private static final long TTL_MILLIS = 5 * 60 * 1000L;

    private final Map<String, CaptchaEntry> store = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public record Captcha(String captchaId, String image) {
    }

    private record CaptchaEntry(String code, long expireAt) {
    }

    public Captcha generate() {
        StringBuilder code = new StringBuilder(CODE_LEN);
        for (int i = 0; i < CODE_LEN; i++) {
            code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        store.put(captchaId, new CaptchaEntry(code.toString(), System.currentTimeMillis() + TTL_MILLIS));
        return new Captcha(captchaId, "data:image/png;base64," + drawImage(code.toString()));
    }

    /** 验证码不存在/过期/错误都返回 false；每次校验后删除（一次性）。 */
    public boolean validate(String captchaId, String input) {
        if (captchaId == null || input == null) {
            return false;
        }
        CaptchaEntry entry = store.remove(captchaId);
        if (entry == null || System.currentTimeMillis() > entry.expireAt()) {
            return false;
        }
        return entry.code().equalsIgnoreCase(input.trim());
    }

    private String drawImage(String code) {
        int width = 120, height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);
            // 干扰线
            for (int i = 0; i < 6; i++) {
                g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
                g.drawLine(random.nextInt(width), random.nextInt(height),
                        random.nextInt(width), random.nextInt(height));
            }
            // 字符
            g.setFont(new Font("SansSerif", Font.BOLD, 26));
            for (int i = 0; i < code.length(); i++) {
                g.setColor(new Color(random.nextInt(120), random.nextInt(120), random.nextInt(120)));
                g.drawString(String.valueOf(code.charAt(i)), 14 + i * 26, 29 + random.nextInt(5) - 2);
            }
            // 噪点
            for (int i = 0; i < 40; i++) {
                g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
                g.fillRect(random.nextInt(width), random.nextInt(height), 1, 1);
            }
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("生成验证码图片失败", e);
        }
    }
}
