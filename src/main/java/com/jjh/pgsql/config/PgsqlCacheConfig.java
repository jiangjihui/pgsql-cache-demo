package com.jjh.pgsql.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class PgsqlCacheConfig {

    @Bean
    public CommandLineRunner initTables(JdbcTemplate jdbcTemplate) {
        return args -> {
            // 创建 KV 表
            jdbcTemplate.execute("CREATE UNLOGGED TABLE IF NOT EXISTS pgsql_kv (" +
                "key VARCHAR(255) PRIMARY KEY, " +
                "value TEXT NOT NULL, " +
                "expire_at TIMESTAMP WITH TIME ZONE, " +
                "created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(), " +
                "updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW())");

            jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_pgsql_kv_expire ON pgsql_kv(expire_at)");

            // 创建 Hash 表
            jdbcTemplate.execute("CREATE UNLOGGED TABLE IF NOT EXISTS pgsql_hash (" +
                "key VARCHAR(255) NOT NULL, " +
                "field VARCHAR(255) NOT NULL, " +
                "value TEXT NOT NULL, " +
                "updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(), " +
                "PRIMARY KEY (key, field))");

            jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_pgsql_hash_key ON pgsql_hash(key)");

            // 创建 List 表
            jdbcTemplate.execute("CREATE UNLOGGED TABLE IF NOT EXISTS pgsql_list (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "key VARCHAR(255) NOT NULL, " +
                "value TEXT NOT NULL, " +
                "created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW())");

            jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_pgsql_list_key ON pgsql_list(key)");
        };
    }
}
