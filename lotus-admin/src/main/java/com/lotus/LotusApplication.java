package com.lotus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author lotus
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class LotusApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(LotusApplication.class, args);
        System.out.println("(♥♥♥♥♥♥♥♥♥♥ 荷叶点评启动成功 ♥♥♥♥♥♥♥♥♥♥  \n" );
    }
}



