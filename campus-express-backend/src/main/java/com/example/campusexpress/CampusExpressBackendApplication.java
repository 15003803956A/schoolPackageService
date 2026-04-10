package com.example.campusexpress;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.campusexpress.mapper")
public class CampusExpressBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusExpressBackendApplication.class, args);
    }
}
