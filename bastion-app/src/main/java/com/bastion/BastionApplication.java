package com.bastion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author itorac
 */
@Slf4j
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class BastionApplication
{

    public static void main(String[] args)
    {
        SpringApplication.run(BastionApplication.class, args);
        log.info("============================================");
        log.info("bastion boot后台管理系统启动成功");
        log.info("============================================");
    }
}