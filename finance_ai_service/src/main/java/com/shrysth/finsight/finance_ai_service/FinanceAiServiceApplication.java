package com.shrysth.finsight.finance_ai_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients 
@EnableDiscoveryClient 
public class FinanceAiServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinanceAiServiceApplication.class, args);
	}

}
