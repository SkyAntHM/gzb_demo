package com.gzbjk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author gzbjk
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class GzbjkApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(GzbjkApplication.class, args);
        System.out.println("\n" +
                "   ____  _____ ____  _  __ ____\n" +
                "  / ___||__  // ___|| |/ /| __ )\n" +
                " | |  _   / / \\___ \\|   / |  _ \\\n" +
                " | |_| | / /_  ___) |   \\ | |_) |\n" +
                "  \\____|/____||____/|_|\\_\\|____/\n" +
                "\n  GZBJK 启动成功！");
    }
}
