package cn.iocoder.aios.module.graph.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * Neo4j 优雅降级配置
 *
 * 当 aios.graph.neo4j.enabled=false（默认）时，此配置类生效
 * Neo4j 的自动配置已在 application.yml 中排除，不会尝试连接
 *
 * 当 aios.graph.neo4j.enabled=true 时，需要：
 * 1. 取消 application.yml 中 Neo4j AutoConfiguration 的排除
 * 2. 配置 spring.neo4j.uri/username/password
 */
@Configuration
@ConditionalOnProperty(prefix = "aios.graph.neo4j", name = "enabled", havingValue = "false", matchIfMissing = true)
public class Neo4jGracefulConfig {

    // Neo4j 未启用时的占位配置
    // 实际的 Neo4j 连接排除在 application.yml 中完成

}
