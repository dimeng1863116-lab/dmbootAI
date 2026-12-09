package com.example.dmboot;

import org.springframework.boot.SpringApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"com.example.dmboot.mapper", "com.example.dmboot.ai.mapper", "com.example.dmboot.green.mapper"})
public class DmbootAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(DmbootAiApplication.class, args);
    }

}
