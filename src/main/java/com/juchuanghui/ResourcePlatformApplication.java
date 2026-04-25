package com.juchuanghui;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.util.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 资源下载管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.juchuanghui.mapper")
public class ResourcePlatformApplication {

    private static final Logger logger = LoggerFactory.getLogger(ResourcePlatformApplication.class);

    public static void main(String[] args) {
        ApplicationContext applicationContext = SpringApplication.run(ResourcePlatformApplication.class, args);
        printStartFlag(applicationContext);
    }

    public static void printStartFlag(ApplicationContext applicationContext) {
        Environment environment = applicationContext.getEnvironment();
        String[] profiles = environment.getActiveProfiles();
        String activeProfile = profiles.length > 0 ? profiles[0] : "default";
        activeProfile = activeProfile.length() < 4 ? (activeProfile + "    ") : activeProfile;
        String serverPort = environment.getProperty("server.port");
        String serverName = environment.getProperty("spring.application.name");
        serverName = ObjectUtils.isEmpty(serverName) ? "" : "启动项目：" + serverName;
        logger.warn("\r\n" +
                "\r\n>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" +
                "\r\n>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" +
                "\r\n                                                                              " +
                "\r\n              (♥◠‿◠)ﾉ  启动成功   (♥◠‿◠)ﾉ                                    " +
                "\r\n                  " + serverName + "                                   " +
                "\r\n                  启动环境: " + activeProfile + "                        " +
                "\r\n                  启动端口: " + serverPort + "                           " +
                "\r\n                                                                              " +
                "\r\n<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<" +
                "\r\n<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<" +
                "\r\n");
    }
}
