package com.bulletinboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.bulletinboard.core",
        "com.bulletinboard.modules"
})
@EntityScan(basePackages = {
        "com.bulletinboard.core.entity",
        "com.bulletinboard.modules.*.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.bulletinboard.core.repository",
        "com.bulletinboard.modules.*.repository"
})
public class BulletinBoardApplication {
    public static void main(String[] args) {
        SpringApplication.run(BulletinBoardApplication.class, args);
    }
}
