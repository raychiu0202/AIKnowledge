package cn.iocoder.aios.module.graph.config;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Neo4j 配置属性
 *
 * 通过 aios.graph.neo4j.enabled=true 开启 Neo4j 连接
 * 默认关闭，系统使用 MySQL 作为图谱主存储，Neo4j 仅用于高级图查询
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "aios.graph.neo4j")
@ConditionalOnProperty(prefix = "aios.graph.neo4j", name = "enabled", havingValue = "true")
public class Neo4jProperties {

    /**
     * 是否启用 Neo4j
     */
    private boolean enabled = false;

    /**
     * Neo4j 连接 URL
     */
    private String url = "bolt://localhost:7687";

    /**
     * 用户名
     */
    private String username = "neo4j";

    /**
     * 密码
     */
    private String password = "neo4j123";

    /**
     * 数据库名
     */
    private String database = "neo4j";

}
