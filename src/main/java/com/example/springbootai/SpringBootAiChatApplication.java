package com.example.springbootai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.springbootai.mapper")
public class SpringBootAiChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootAiChatApplication.class, args);
    }

}