package com.data.trans;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Cook assistant server entry point.
 */
@SpringBootApplication
@MapperScan("com.data.trans.mapper")
public class CookAssistantServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CookAssistantServerApplication.class, args);
    }
}
