package com.caorulin.aicodehelper.config;

import com.caorulin.aicodehelper.service.SystemConfigService;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * PGVector 配置
 */
@Slf4j
@Configuration
public class PgVectorConfig {

    @Resource
    private SystemConfigService systemConfigService;

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        // 从数据库获取配置
        boolean enabled = systemConfigService.getBooleanConfig("storage.enabled", true);
        String storageType = systemConfigService.getConfigValue("storage.type", "pgvector");
        
        if (!enabled) {
            log.warn("存储未启用，使用内存存储");
            return new InMemoryEmbeddingStore<>();
        }

        try {
            if ("pgvector".equals(storageType)) {
                log.info("初始化 PGVector 向量存储...");
                return createPgVectorStore();
            } else {
                log.warn("未知存储类型：{}，使用内存存储", storageType);
                return new InMemoryEmbeddingStore<>();
            }
        } catch (Exception e) {
            log.error("PGVector 初始化失败，降级到内存存储：{}", e.getMessage());
            return new InMemoryEmbeddingStore<>();
        }
    }

    private EmbeddingStore<TextSegment> createPgVectorStore() {
        // 从数据库获取 PostgreSQL 配置
        String host = systemConfigService.getConfigValue("postgres.host", "172.16.62.254");
        int port = Integer.parseInt(systemConfigService.getConfigValue("postgres.port", "5432"));
        String database = systemConfigService.getConfigValue("postgres.database", "ai_code_helper");
        String username = systemConfigService.getConfigValue("postgres.username", "postgres");
        String password = systemConfigService.getConfigValue("postgres.password", "postgres123456");
        String table = systemConfigService.getConfigValue("pgvector.table", "embeddings");
        int dimension = Integer.parseInt(systemConfigService.getConfigValue("vector.dimension", "1536"));
        
        return PgVectorEmbeddingStore.builder()
                .host(host)
                .port(port)
                .database(database)
                .user(username)
                .password(password)
                .table(table)
                .dimension(dimension)
                .build();
    }
}
