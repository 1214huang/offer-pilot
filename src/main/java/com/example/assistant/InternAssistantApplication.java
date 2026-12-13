package com.example.assistant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OfferPilot 后端启动类。
 * 启动 Spring Boot，并扫描 mapper 包下的 MyBatis-Plus Mapper。
 */
@SpringBootApplication
@MapperScan("com.example.assistant.mapper")
public class InternAssistantApplication {

	public static void main(String[] args) {
		SpringApplication.run(InternAssistantApplication.class, args);
	}

}
