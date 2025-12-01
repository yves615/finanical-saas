package com.finance.saas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 财务SaaS系统启动类
 * 
 * @author Financial System
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class FinancialSaasApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancialSaasApplication.class, args);
        System.out.println("""
            
            ====================================
            财务SaaS系统启动成功！
            ====================================
            """);
    }
}
