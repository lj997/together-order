package com.example.togetherorder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.togetherorder.mapper")
public class TogetherOrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(TogetherOrderApplication.class, args);
    }
}
