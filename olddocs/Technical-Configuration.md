# 企业级 AI 知识库管理平台 - 技术配置文档

**版本**：1.2
**日期**：2026-05-04
**文档类型**：技术配置参考文档

> **升级完成**：Spring Boot 3.x 升级已于 2026-05-03 完成（Spring Boot 3.4.7 + JDK 17），AI 模块已启用。详见 TaskMonitoring.md 功能模块4.5。

**文档说明**：
- 本文档整合了AIOS系统技术配置和企业级AI知识库平台的专用配置
- 包含数据库、缓存、文件存储、AI模型等核心配置说明
- 供开发和运维人员参考使用

---

## 1. 项目配置

### 1.1 主配置文件

#### application.yaml
主配置文件，定义项目基本配置和公共模块：

```yaml
spring:
  application:
    name: aios-server
  profiles:
    active: local
  main:
    allow-circular-references: true # 允许循环依赖

server:
  port: 48080
  servlet:
    context-path: /admin-api

# 项目信息
aios:
  info:
    base-package: cn.iocoder.aios
    version: 1.0.0
    author: AI Knowledge Team
```

#### application-local.yaml
本地开发环境配置：

```yaml
server:
  port: 48080

# 数据库配置
spring:
  datasource:
    dynamic:
      primary: master
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/ak_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
          username: ak_app
          password: ak_app_password
          driver-class-name: com.mysql.cj.jdbc.Driver
        slave:
          lazy: true
          url: jdbc:mysql://localhost:3306/ak_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
          username: ak_readonly
          password: ak_readonly_password
          driver-class-name: com.mysql.cj.jdbc.Driver

# Redis配置
spring:
  redis:
    host: 127.0.0.1
    port: 6379
    password:
    database: 0
    timeout: 5000
    lettuce:
      pool:
        max-active: 20
        max-wait: -1
        max-idle: 10
        min-idle: 0

# 日志配置
logging:
  level:
    cn.iocoder.aios: debug
    org.springframework: warn
    com.baomidou.mybatisplus: debug
  file:
    name: logs/aios.log
    max-size: 10MB
    max-history: 30
```

### 1.2 核心组件配置

#### MyBatis Plus配置
```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: NONE
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
    banner: false
  type-aliases-package: cn.iocoder.aios.module.*.dal.dataobject
```

#### Sa-Token配置
```yaml
sa-token:
  token-name: Authorization
  timeout: 7200
  active-timeout: 7200
  dynamic-active-timeout: true
  is-concurrent: true
  is-share: false
  is-read-header: true
  is-read-cookie: false
  token-prefix: "Bearer"
  jwt-secret-key: abcdefghijklmnopqrstuvwxyz1234567890
```

#### Swagger配置
```yaml
springdoc:
  api-docs:
    enabled: true
    path: /v3/api-docs
  swagger-ui:
    enabled: true
    path: /swagger-ui
knife4j:
  enable: true
  setting:
    language: zh_cn
    enable-swagger-models: true
    enable-document-manage: true
    enable-version: true
```

---

## 2. 数据库配置

### 2.1 数据源配置

#### 多数据源配置
```yaml
spring:
  datasource:
    dynamic:
      primary: master # 主数据源
      strict: false # 严格模式，未匹配到数据源时报错
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/ak_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
          username: ak_app
          password: ak_app_password
          driver-class-name: com.mysql.cj.jdbc.Driver
        slave:
          lazy: true
          url: jdbc:mysql://localhost:3306/ak_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
          username: ak_readonly
          password: ak_readonly_password
          driver-class-name: com.mysql.cj.jdbc.Driver
```

#### 连接池配置
```yaml
spring:
  datasource:
    dynamic:
      druid:
        initial-size: 5
        min-idle: 5
        max-active: 50
        max-wait: 60000
        time-between-eviction-runs-millis: 60000
        min-evictable-idle-time-millis: 300000
        max-evictable-idle-time-millis: 900000
        validation-query: SELECT 1
        test-while-idle: true
        test-on-borrow: false
        test-on-return: false
        pool-prepared-statements: true
        max-pool-prepared-statement-per-connection-size: 20
        filters: stat,wall,log4j2
        connection-properties: druid.stat.mergeSql=true;druid.stat.slowSqlMillis=5000
        web-stat-filter:
          enabled: true
          url-pattern: /*
          exclusions: "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*"
        stat-view-servlet:
          enabled: true
          url-pattern: /druid/*
          reset-enable: false
          login-username: admin
          login-password: admin123
```

### 2.2 分页配置

#### 分页插件配置
```java
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInnerInterceptor.setMaxLimit(500L); // 单页分页条数限制
        paginationInnerInterceptor.setOverflow(false); // 溢出总页数后是否进行处理
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        return interceptor;
    }
}
```

#### 分页查询示例
```java
@GetMapping("/page")
public Result<Page<DocVO>> page(DocPageReqVO reqVO) {
    // 分页查询
    Page<DocDO> page = docMapper.selectPage(reqVO.buildPage(), 
        new LambdaQueryWrapper<DocDO>()
            .like(StringUtils.isNotBlank(reqVO.getName()), DocDO::getName, reqVO.getName())
            .eq(reqVO.getCategoryId() != null, DocDO::getCategoryId, reqVO.getCategoryId())
            .eq(DocDO::getDeleted, 0)
            .orderByDesc(DocDO::getUploadTime)
    );
    return Result.success(DocConvert.INSTANCE.convertPage(page));
}
```

### 2.3 数据加密配置

#### 加密配置
```yaml
mybatis-encryptor:
  enable: true
  algorithm: AES
  encode: BASE64
  password: your-encryption-key-32-chars
```

#### 加注解使用
```java
@EncryptedField
private String password;
```

---

## 3. 缓存配置

### 3.1 Redis配置

#### 基础配置
```yaml
spring:
  cache:
    type: REDIS
    redis:
      time-to-live: 1h
      cache-null-values: false
      key-prefix: "ak_cache:"
      use-key-prefix: true
```

#### Redis配置类
```java
@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // 设置key的序列化方式
        template.setKeySerializer(new StringRedisSerializer());
        // 设置hash key的序列化方式
        template.setHashKeySerializer(new StringRedisSerializer());
        // 设置value的序列化方式
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        // 设置hash value的序列化方式
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1)) // 默认缓存1小时
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
            .disableCachingNullValues(); // 不缓存null值
        
        return RedisCacheManager.builder(factory)
            .cacheDefaults(config)
            .transactionAware()
            .build();
    }
}
```

#### 缓存使用示例
```java
@Service
public class DocService {

    @Cacheable(cacheNames = "doc", key = "#id", unless = "#result == null")
    public DocVO getDoc(Long id) {
        return docMapper.selectById(id);
    }

    @CacheEvict(cacheNames = "doc", key = "#id")
    public void deleteDoc(Long id) {
        docMapper.deleteById(id);
    }

    @CachePut(cacheNames = "doc", key = "#doc.id")
    public DocVO updateDoc(DocDO doc) {
        docMapper.updateById(doc);
        return DocConvert.INSTANCE.convert(doc);
    }
}
```

### 3.2 本地缓存配置

#### 本地缓存配置
```yaml
spring:
  cache:
    type: SIMPLE
    cache-names:
      - local_user
      - local_dict
```

#### Caffeine本地缓存
```java
@Configuration
public class CaffeineConfig {

    @Bean
    public Cache<String, Object> caffeineCache() {
        return Caffeine.newBuilder()
            // 设置最后一次写入或访问后经过固定时间过期
            .expireAfterWrite(30, TimeUnit.MINUTES)
            // 初始的缓存空间大小
            .initialCapacity(100)
            // 缓存的最大条数
            .maximumSize(1000)
            .build();
    }
}
```

---

## 4. 文件存储配置

### 4.1 MinIO配置

#### MinIO配置
```yaml
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: ai-knowledge
  secure: false
```

#### MinIO配置类
```java
@Configuration
@ConfigurationProperties(prefix = "minio")
@Data
public class MinioConfig {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private Boolean secure;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
            .endpoint(endpoint)
            .credentials(accessKey, secretKey)
            .secure(secure)
            .build();
    }
}
```

#### MinIO文件服务
```java
@Service
public class MinioService {

    @Autowired
    private MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    /**
     * 上传文件
     */
    public String uploadFile(MultipartFile file, String folder) throws Exception {
        String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
        String objectName = folder + "/" + filename;

        minioClient.putObject(
            PutObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build()
        );

        return objectName;
    }

    /**
     * 下载文件
     */
    public InputStream downloadFile(String objectName) throws Exception {
        return minioClient.getObject(
            GetObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build()
        );
    }

    /**
     * 删除文件
     */
    public void deleteFile(String objectName) throws Exception {
        minioClient.removeObject(
            RemoveObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build()
        );
    }

    /**
     * 获取文件URL
     */
    public String getFileUrl(String objectName, int expires) throws Exception {
        return minioClient.getPresignedObjectUrl(
            GetPresignedObjectUrlArgs.builder()
                .method(Method.GET)
                .bucket(bucketName)
                .object(objectName)
                .expiry(expires)
                .build()
        );
    }
}
```

### 4.2 本地存储配置

#### 配置文件
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 200MB
      file-size-threshold: 0
      enabled: true

file:
  upload:
    path: /Users/ray/Documents/projects/AIKnowledge/uploads
    url-prefix: /api/files
```

### 4.3 文件上传限制

#### 上传限制配置
```yaml
upload:
  max-file-size: 104857600  # 100MB
  allowed-types:
    - pdf
    - doc
    - docx
    - xls
    - xlsx
    - txt
    - md
    - html
```

---

## 5. AI模型配置

### 5.1 Ollama配置

#### Ollama配置
```yaml
ollama:
  base-url: http://localhost:11434
  model: qwen2:7b
  embedding-model: nomic-embed-text
  timeout: 120000
```

#### Ollama配置类
```java
@Configuration
@ConfigurationProperties(prefix = "ollama")
@Data
public class OllamaConfig {
    private String baseUrl;
    private String model;
    private String embeddingModel;
    private Integer timeout;

    @Bean
    public OllamaClient ollamaClient() {
        return OllamaClient.builder()
            .baseUrl(baseUrl)
            .timeout(timeout)
            .build();
    }
}
```

#### Ollama服务
```java
@Service
public class OllamaService {

    @Autowired
    private OllamaClient ollamaClient;

    @Value("${ollama.model}")
    private String model;

    /**
     * 聊天对话
     */
    public String chat(String message, List<Message> history) throws Exception {
        List<Message> messages = new ArrayList<>();
        messages.addAll(history);
        messages.add(Message.user(message));

        ChatResponse response = ollamaClient.chat(model, messages);
        return response.message().content();
    }

    /**
     * 获取嵌入向量
     */
    public List<Double> getEmbedding(String text) throws Exception {
        EmbeddingResponse response = ollamaClient.embed(ollamaEmbeddingModel, text);
        return response.embedding();
    }

    /**
     * 流式对话
     */
    public Flux<String> chatStream(String message, List<Message> history) {
        List<Message> messages = new ArrayList<>();
        messages.addAll(history);
        messages.add(Message.user(message));

        return ollamaClient.chatStream(model, messages)
            .map(ChatResponse::message)
            .map(Message::content);
    }
}
```

### 5.2 AI配置管理

#### AI配置
```yaml
ai:
  default-model: qwen2:7b
  temperature: 0.7
  max-tokens: 1000
  top-p: 0.9
  frequency-penalty: 0.0
  presence-penalty: 0.0
  rag:
    top-k: 5
    min-similarity: 0.7
    chunk-size: 500
    chunk-overlap: 50
  search:
    default-engine: elasticsearch
    mixed-search:
      default-alpha: 0.7
```

#### AI配置服务
```java
@Service
public class AiConfigService {

    @Value("${ai.default-model}")
    private String defaultModel;

    @Value("${ai.temperature}")
    private Double temperature;

    @Value("${ai.max-tokens}")
    private Integer maxTokens;

    @Value("${ai.rag.top-k}")
    private Integer ragTopK;

    @Value("${ai.rag.min-similarity}")
    private Double ragMinSimilarity;

    public ChatRequest buildChatRequest(String message, List<Message> history) {
        return ChatRequest.builder()
            .model(defaultModel)
            .messages(buildMessages(message, history))
            .temperature(temperature)
            .maxTokens(maxTokens)
            .stream(false)
            .build();
    }

    public Integer getRagTopK() {
        return ragTopK;
    }

    public Double getRagMinSimilarity() {
        return ragMinSimilarity;
    }
}
```

---

## 6. 搜索配置

### 6.1 Elasticsearch配置

#### Elasticsearch配置
```yaml
elasticsearch:
  uris: http://localhost:9200
  username: elastic
  password: elastic_password
  connection-timeout: 10s
  socket-timeout: 60s
```

#### Elasticsearch配置类
```java
@Configuration
public class ElasticsearchConfig {

    @Value("${elasticsearch.uris}")
    private String uris;

    @Value("${elasticsearch.username:}")
    private String username;

    @Value("${elasticsearch.password:}")
    private String password;

    @Bean
    public RestHighLevelClient restHighLevelClient() {
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        if (StringUtils.isNotBlank(username) && StringUtils.isNotBlank(password)) {
            credentialsProvider.setCredentials(AuthScope.ANY,
                new UsernamePasswordCredentials(username, password));
        }

        return new RestHighLevelClient(
            RestClient.builder(HttpHost.create(uris))
                .setHttpClientConfigCallback(httpClientBuilder -> {
                    httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                    return httpClientBuilder;
                })
        );
    }
}
```

### 6.2 搜索服务配置

#### 搜索配置
```yaml
search:
  default-engine: elasticsearch
  index-name: ai_knowledge
  chunk-size: 500
  chunk-overlap: 50
  mixed-search:
    default-alpha: 0.7
  highlight:
    pre-tags: ["<em>"]
    post-tags: ["</em>"]
    fragment-size: 100
    number-of-fragments: 3
```

---

## 7. 安全配置

### 7.1 跨域配置

#### 跨域配置类
```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

### 7.2 XSS防护配置

#### XSS防护
```yaml
xss:
  enabled: true
  excludes: 
    - /system/notice
    - /doc/content
  url-patterns: 
    - /system/*
    - /admin/*
    - /monitor/*
```

### 7.3 SQL注入防护

#### SQL注入防护
```yaml
sql-injection:
  enabled: true
  excludes: 
    - /report/*
  url-patterns: 
    - /admin-api/*
```

---

## 8. 日志配置

### 8.1 日志配置

#### 日志配置
```yaml
logging:
  level:
    root: INFO
    cn.iocoder.aios: DEBUG
    org.springframework: WARN
    org.springframework.web: DEBUG
    com.baomidou.mybatisplus: DEBUG
    org.springframework.jdbc: DEBUG
  pattern:
    console: '%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n'
    file: '%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n'
  file:
    name: logs/aios.log
    max-size: 100MB
    max-history: 30
    total-size-cap: 10GB
```

### 8.2 Logback配置

#### logback-spring.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <property name="LOG_PATH" value="logs"/>
    <property name="APP_NAME" value="aios"/>

    <!-- 控制台输出 -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
            <charset>UTF-8</charset>
        </encoder>
    </appender>

    <!-- 文件输出 -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_PATH}/${APP_NAME}.log</file>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
            <charset>UTF-8</charset>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_PATH}/${APP_NAME}-%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <timeBasedFileNamingAndTriggeringPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                <maxFileSize>100MB</maxFileSize>
            </timeBasedFileNamingAndTriggeringPolicy>
            <maxHistory>30</maxHistory>
            <totalSizeCap>10GB</totalSizeCap>
        </rollingPolicy>
    </appender>

    <!-- 错误日志单独输出 -->
    <appender name="ERROR_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_PATH}/${APP_NAME}-error.log</file>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
            <charset>UTF-8</charset>
        </encoder>
        <filter class="ch.qos.logback.classic.filter.LevelFilter">
            <level>ERROR</level>
            <onMatch>ACCEPT</onMatch>
            <onMismatch>DENY</onMismatch>
        </filter>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_PATH}/${APP_NAME}-error-%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
        <appender-ref ref="ERROR_FILE"/>
    </root>
</configuration>
```

---

## 9. 监控配置

### 9.1 Actuator配置

#### 监控端点
```yaml
management:
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
      show-components: always
  metrics:
    export:
      prometheus:
        enabled: true
```

#### 健康检查
```bash
curl http://localhost:48080/actuator/health
```

### 9.2 Prometheus配置

#### Prometheus配置
```yaml
prometheus:
  enabled: true
  path: /actuator/prometheus
  descriptions: true
```

### 9.3 自定义健康检查

#### 健康检查配置
```java
@Component
public class AiHealthIndicator implements HealthIndicator {

    @Autowired
    private OllamaClient ollamaClient;

    @Override
    public Health health() {
        try {
            // 检查AI服务状态
            ListResponse models = ollamaClient.listModels();
            return Health.up()
                .withDetail("models", models.models())
                .withDetail("status", "healthy")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("error", e.getMessage())
                .withDetail("status", "unhealthy")
                .build();
        }
    }
}
```

---

## 10. 定时任务配置

### 10.1 定时任务配置

#### 启用调度
```java
@EnableScheduling
@SpringBootApplication
public class AiosApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiosApplication.class, args);
    }
}
```

### 10.2 定时任务示例

#### 文档处理任务
```java
@Component
public class DocProcessTask {

    @Autowired
    private DocService docService;

    @Autowired
    private EmbeddingService embeddingService;

    /**
     * 每天凌晨2点处理待切片的文档
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void processPendingDocs() {
        log.info("开始处理待切片的文档");
        List<DocDO> pendingDocs = docService.getPendingDocs();
        for (DocDO doc : pendingDocs) {
            try {
                embeddingService.processDoc(doc.getId());
            } catch (Exception e) {
                log.error("处理文档失败: {}", doc.getName(), e);
            }
        }
        log.info("文档处理完成，共处理{}个文档", pendingDocs.size());
    }

    /**
     * 每5分钟检查文件处理任务状态
     */
    @Scheduled(fixedRate = 300000)
    public void checkFileTasks() {
        log.debug("检查文件处理任务状态");
        // 检查并更新任务状态
    }
}
```

---

## 11. 消息队列配置

### 11.1 RocketMQ配置（可选）

#### 基础配置
```yaml
rocketmq:
  name-server: 127.0.0.1:9876
  producer:
    group: ai-knowledge-producer
    send-message-timeout: 3000
    retry-times-when-send-failed: 2
```

#### 生产者配置
```java
@Service
public class DocService {
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    
    public void uploadDoc(DocDO doc) {
        // 上传文档
        docMapper.insert(doc);
        // 发送消息到队列
        rocketMQTemplate.convertAndSend("doc-upload-topic", doc.getId());
    }
}
```

#### 消费者配置
```java
@Component
@RocketMQMessageListener(topic = "doc-upload-topic", consumerGroup = "doc-process-group")
public class DocProcessConsumer implements RocketMQListener<Long> {
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Override
    public void onMessage(Long docId) {
        // 处理文档切片和向量化
        embeddingService.processDoc(docId);
    }
}
```

---

## 12. WebSocket配置

### 12.1 WebSocket配置

#### WebSocket配置类
```java
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private WebSocketHandler webSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(webSocketHandler, "/ws")
                .setAllowedOrigins("*")
                .withSockJS();
    }
}
```

#### WebSocket处理器
```java
@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = session.getUri().getQuery();
        // 验证token
        sessions.put(session.getId(), session);
        log.info("WebSocket连接建立，当前连接数：{}", sessions.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 处理消息
        String payload = message.getPayload();
        log.info("收到消息：{}", payload);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        log.info("WebSocket连接关闭，当前连接数：{}", sessions.size());
    }

    /**
     * 广播消息
     */
    public void broadcast(String message) {
        sessions.values().forEach(session -> {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (Exception e) {
                log.error("发送消息失败", e);
            }
        });
    }

    /**
     * 发送消息给指定用户
     */
    public void sendToUser(String userId, String message) {
        sessions.values().forEach(session -> {
            try {
                String token = session.getUri().getQuery();
                // 根据token解析用户ID，如果匹配则发送
                if (token != null && token.contains(userId)) {
                    session.sendMessage(new TextMessage(message));
                }
            } catch (Exception e) {
                log.error("发送消息失败", e);
            }
        });
    }
}
```

---

## 13. 多租户配置

### 13.1 租户配置

#### 基础配置
```yaml
aios:
  tenant:
    enable: true
    ignore-urls:
      - /auth/login
      - /auth/logout
      - /captcha/*
    ignore-tables:
      - sys_user_role
      - sys_role_menu
      - sys_dict_data
```

#### 租户注解
```java
@SaCheckPermission(value = {"doc:list", "tenant:list"})
public Result<Page<DocVO>> page(DocPageReqVO reqVO) {
    // 获取当前租户ID
    Long tenantId = TenantContextHolder.getTenantId();
    // 查询数据时自动过滤租户
    Page<DocDO> page = docMapper.selectPage(reqVO.buildPage(), 
        new LambdaQueryWrapper<DocDO>()
            .eq(DocDO::getTenantId, tenantId)
    );
    return Result.success(DocConvert.INSTANCE.convertPage(page));
}
```

---

## 14. 环境变量配置

### 14.1 环境变量

#### 生产环境配置
```yaml
server:
  port: 48080

spring:
  datasource:
    dynamic:
      datasource:
        master:
          url: ${MYSQL_URL:jdbc:mysql://localhost:3306/ak_db}
          username: ${MYSQL_USERNAME:ak_app}
          password: ${MYSQL_PASSWORD:ak_app_password}

  redis:
    host: ${REDIS_HOST:127.0.0.1}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}

minio:
  endpoint: ${MINIO_ENDPOINT:http://localhost:9000}
  access-key: ${MINIO_ACCESS_KEY:minioadmin}
  secret-key: ${MINIO_SECRET_KEY:minioadmin}

ollama:
  base-url: ${OLLAMA_BASE_URL:http://localhost:11434}
  model: ${OLLAMA_MODEL:qwen2:7b}

elasticsearch:
  uris: ${ES_URIS:http://localhost:9200}
  username: ${ES_USERNAME:elastic}
  password: ${ES_PASSWORD:elastic_password}
```

---

## 15. 部署配置

### 15.1 Docker配置

#### Dockerfile
```dockerfile
FROM openjdk:17-jre-alpine

# 设置工作目录
WORKDIR /app

# 复制jar包
COPY aios-server.jar /app/aios-server.jar

# 设置时区
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    apk del tzdata

# 暴露端口
EXPOSE 48080

# 启动应用
ENTRYPOINT ["java", "-jar", "-Xms512m", "-Xmx1024m", "/app/aios-server.jar"]
```

#### docker-compose.yml
```yaml
version: '3.8'

services:
  # MySQL
  mysql:
    image: mysql:8.0
    container_name: ai-knowledge-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: ak_db
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
    networks:
      - ai-network

  # Redis
  redis:
    image: redis:6.2-alpine
    container_name: ai-knowledge-redis
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    networks:
      - ai-network

  # Elasticsearch
  elasticsearch:
    image: elasticsearch:8.8.2
    container_name: ai-knowledge-es
    environment:
      - discovery.type=single-node
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
      - xpack.security.enabled=false
    ports:
      - "9200:9200"
      - "9300:9300"
    volumes:
      - es-data:/usr/share/elasticsearch/data
    networks:
      - ai-network

  # MinIO
  minio:
    image: minio/minio:latest
    container_name: ai-knowledge-minio
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: minioadmin
      MINIO_ROOT_PASSWORD: minioadmin
    ports:
      - "9000:9000"
      - "9001:9001"
    volumes:
      - minio-data:/data
    networks:
      - ai-network

  # Ollama
  ollama:
    image: ollama/ollama:latest
    container_name: ai-knowledge-ollama
    ports:
      - "11434:11434"
    volumes:
      - ollama-data:/root/.ollama
    networks:
      - ai-network

  # AIOS应用
  aios:
    build: .
    container_name: ai-knowledge-app
    ports:
      - "48080:48080"
    depends_on:
      - mysql
      - redis
      - elasticsearch
      - minio
      - ollama
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    networks:
      - ai-network

volumes:
  mysql-data:
  redis-data:
  es-data:
  minio-data:
  ollama-data:

networks:
  ai-network:
    driver: bridge
```

---

**文档维护说明**：
1. 本文档为技术配置参考，开发部署时请参考本文档
2. 配置变更时请及时更新本文档
3. 敏感信息（密码、密钥）请使用环境变量或加密配置
4. 生产环境部署前请仔细检查所有配置参数

**修订历史**：
- v1.0 (2026-04-28)：整合AIOS技术配置和企业级AI知识库平台专用配置，创建统一的技术配置文档
- v1.1 (2026-05-03)：添加 Spring Boot 3.x 升级提示，更新 AI 模块兼容性说明
