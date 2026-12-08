package com.example.dmboot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.nio.file.Paths;

/**
 * 启动完成日志：上下文刷新后、开始对外服务前打印一行可一眼看到的横幅，
 * 说明后端已经起来了、在哪个端口、数据存在磁盘哪里、连的是哪个库。
 *
 * <p>只记安全信息：端口、存储目录绝对路径、数据库主机 + 库名。绝不记
 * JDBC URL 原文、用户名、密码、JWT 密钥。</p>
 */
@Slf4j
@Component
public class StartupLogRunner implements ApplicationRunner {

    @Value("${server.port:8080}")
    private int port;

    @Value("${app.storage.base-dir:./data}")
    private String storageBaseDir;

    @Value("${spring.datasource.url:}")
    private String jdbcUrl;

    @Override
    public void run(ApplicationArguments args) {
        String storageDir = Paths.get(storageBaseDir).toAbsolutePath().normalize().toString();
        String database = parseDatabase(jdbcUrl);
        log.info("========== dmbootAI 启动完成 ==========");
        log.info("服务地址: http://localhost:{}", port);
        log.info("数据库: {}", database);
        log.info("存储目录: {}", storageDir);
        log.info("=====================================");
    }

    /**
     * 只从 JDBC URL 里取主机 + 端口 + 库名，例如
     * jdbc:postgresql://localhost:5432/dm_boot?... -> localhost:5432/dm_boot。
     * 解析失败返回 "未知"，绝不原样输出 URL。
     */
    private String parseDatabase(String url) {
        if (url == null || url.isBlank()) {
            return "未知";
        }
        try {
            String withoutJdbc = url.startsWith("jdbc:") ? url.substring("jdbc:".length()) : url;
            URI uri = new URI(withoutJdbc);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || host.isBlank() || path == null || path.isBlank()) {
                return "未知";
            }
            String dbName = path.startsWith("/") ? path.substring(1) : path;
            int dbPort = uri.getPort();
            return dbPort > 0 ? host + ":" + dbPort + "/" + dbName : host + "/" + dbName;
        } catch (Exception e) {
            return "未知";
        }
    }
}
