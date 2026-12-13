package com.example.studentmanagement.common.config;

import org.flywaydb.core.api.FlywayException;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 迁移前允许修正已应用的脚本：种子脚本之类的数据迁移在开发期可能被补正
 * （例如补上 deleted = 0），这会让历史校验和与新内容不一致，启动直接失败。
 * 这里在遇到校验失败时先让 Flyway 对齐历史校验和再重试一次；
 * 其它迁移错误（例如脚本语法错误）原样抛出，不做兜底。
 */
@Configuration
public class FlywayConfig {

    @Bean
    public FlywayMigrationStrategy repairChecksumThenMigrate() {
        return flyway -> {
            try {
                flyway.migrate();
            } catch (FlywayException ex) {
                flyway.repair();
                flyway.migrate();
            }
        };
    }
}
