package com.yabo.configuration;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.protocol.ProtocolVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisClusterConnection;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisSentinelConnection;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.jdbc.datasource.AbstractDataSource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.PreDestroy;
import javax.sql.DataSource;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 从 Vault Agent 输出的文件初始化并热切换 MySQL、Redis 凭据。
 */
@Configuration
@EnableScheduling
@Profile("!local")
@PropertySource(
        value = "file:/vault/secrets/db.properties",
        encoding = "UTF-8"
)
public class VaultConfigRefresher {

    private static final Logger log = LoggerFactory.getLogger(VaultConfigRefresher.class);

    private final AtomicReference<HikariDataSource> activePool = new AtomicReference<>();
    private final AtomicReference<LettuceConnectionFactory> activeRedisFactory =
            new AtomicReference<>();
    private final AtomicInteger poolNumber = new AtomicInteger();

    private final ExecutorService oldPoolCloser = Executors.newCachedThreadPool(r -> {
        Thread thread = new Thread(r, "vault-old-pool-closer");
        thread.setDaemon(true);
        return thread;
    });

    @Value("${vault.db.credentials-file:/vault/secrets/db.properties}")
    private String credentialsFile;

    @Value("${vault.db.drain-timeout-ms:300000}")
    private long drainTimeoutMs;

    @Value("${spring.datasource.hikari.maximum-pool-size:10}")
    private int maximumPoolSize;

    @Value("${spring.datasource.hikari.minimum-idle:0}")
    private int minimumIdle;

    @Value("${spring.datasource.hikari.connection-timeout:10000}")
    private long connectionTimeoutMs;

    @Value("${spring.datasource.hikari.validation-timeout:5000}")
    private long validationTimeoutMs;

    @Value("${spring.datasource.hikari.max-lifetime:1800000}")
    private long maxLifetimeMs;

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @Value("${spring.redis.database:0}")
    private int redisDatabase;

    @Value("${spring.redis.timeout:3000}")
    private long redisTimeoutMs;

    private volatile String currentLeaseId;
    private volatile String currentJdbcUrl;

    private volatile String currentRedisLeaseId;
    private volatile String currentRedisUsername;
    private volatile String currentRedisPassword;

    /**
     * RedisTemplate 和消息监听容器始终注入这个稳定的代理 Bean。
     * 动态凭据轮换时只替换代理内部指向的真实 LettuceConnectionFactory。
     */
    @Bean(name = "redisConnectionFactory")
    @Primary
    public RedisConnectionFactory redisConnectionFactory() throws Exception {
        Properties properties = readProperties();
        LettuceConnectionFactory firstFactory = createAndVerifyRedisFactory(properties);

        activeRedisFactory.set(firstFactory);
        currentRedisLeaseId = required(properties, "vault.redis.lease_id");
        currentRedisUsername = required(properties, "spring.redis.username");
        currentRedisPassword = required(properties, "spring.redis.password");

        log.info("Vault Redis 动态凭据加载成功，初始连接已建立");
        return new SwitchingRedisConnectionFactory(activeRedisFactory);
    }

    /**
     * 这个代理 DataSource 始终把新请求转发给当前生效的 HikariCP。
     */
    @Bean
    @Primary
    public DataSource dataSource() throws Exception {
        log.info("Vault 数据库凭据加载开始--");
        Properties properties = readProperties();
        HikariDataSource firstPool = createAndVerifyPool(properties);

        activePool.set(firstPool);
        currentLeaseId = required(properties, "vault.lease_id");
        currentJdbcUrl = required(properties, "spring.datasource.url");

        log.info("Vault 数据库凭据加载成功，初始连接池已建立");

        return new AbstractDataSource() {
            @Override
            public Connection getConnection() throws SQLException {
                HikariDataSource pool = activePool.get();
                if (pool == null) {
                    throw new SQLException("当前没有可用的数据库连接池");
                }
                return pool.getConnection();
            }

            @Override
            public Connection getConnection(String username, String password) throws SQLException {
                HikariDataSource pool = activePool.get();
                if (pool == null) {
                    throw new SQLException("当前没有可用的数据库连接池");
                }
                return pool.getConnection(username, password);
            }
        };
    }

    /**
     * Vault Agent 即使通过临时文件加 rename 的方式更新，下一次轮询也能读取完整文件。
     */
    @Scheduled(fixedDelayString = "${vault.db.refresh-ms:2000}")
    public synchronized void reloadIfChanged() {
        try {
            Properties properties = readProperties();

            // Redis 使用独立租约。Redis 更新失败不影响后面的 MySQL 轮换。
            try {
                reloadRedisIfChanged(properties);
            } catch (Exception e) {
                log.error("Redis 动态凭据更新失败，下一次轮询会继续重试", e);
            }

            String newLeaseId = required(properties, "vault.lease_id");
            String newJdbcUrl = required(properties, "spring.datasource.url");

            // 凭据租约和数据库地址都没有改变，不处理 MySQL。
            if (Objects.equals(newLeaseId, currentLeaseId)
                    && Objects.equals(newJdbcUrl, currentJdbcUrl)) {
                return;
            }

            // 先创建并验证新池。这里失败不会修改正在工作的旧池。
            HikariDataSource newPool = createAndVerifyPool(properties);

            // 验证成功以后才切换。切换后，新请求全部从新池获取连接。
            HikariDataSource oldPool = activePool.getAndSet(newPool);
            currentLeaseId = newLeaseId;
            currentJdbcUrl = newJdbcUrl;

            log.info("检测到新的 Vault 数据库租约，HikariCP 已切换到新连接池");

            // 已经开始的事务仍持有旧连接；等待其归还后再关闭旧池。
            if (oldPool != null) {
                oldPoolCloser.execute(() -> closeOldPoolAfterTransactions(oldPool));
            }

        } catch (Exception e) {
            // 不打印用户名和密码；失败时当前连接池保持不变。
            log.error("读取或应用 Vault 最新数据库凭据失败，继续使用当前连接池", e);
        }
    }

    /** 创建并验证新工厂，成功后原子切换；失败时旧工厂保持不变。 */
    private void reloadRedisIfChanged(Properties properties) throws Exception {
        String newLeaseId = required(properties, "vault.redis.lease_id");
        String newUsername = required(properties, "spring.redis.username");
        String newPassword = required(properties, "spring.redis.password");

        if (Objects.equals(newLeaseId, currentRedisLeaseId)
                && Objects.equals(newUsername, currentRedisUsername)
                && Objects.equals(newPassword, currentRedisPassword)) {
            return;
        }

        LettuceConnectionFactory newFactory = createAndVerifyRedisFactory(properties);
        LettuceConnectionFactory oldFactory = activeRedisFactory.getAndSet(newFactory);

        currentRedisLeaseId = newLeaseId;
        currentRedisUsername = newUsername;
        currentRedisPassword = newPassword;

        // 新请求已经通过代理进入新工厂；关闭旧连接，消息订阅随后会自动重连。
        if (oldFactory != null) {
            oldFactory.destroy();
        }

        log.info("检测到新的 Vault Redis 租约，Redis 连接工厂已切换");
    }

    /** 使用 Vault 文件中的动态 ACL 用户名、密码创建真实 Lettuce 工厂。 */
    private LettuceConnectionFactory createAndVerifyRedisFactory(Properties properties)
            throws Exception {
        String username = required(properties, "spring.redis.username");
        String password = required(properties, "spring.redis.password");

        RedisStandaloneConfiguration configuration =
                new RedisStandaloneConfiguration(redisHost, redisPort);
        configuration.setDatabase(redisDatabase);

        LettuceClientConfiguration clientConfiguration =
                LettuceClientConfiguration.builder()
                        .commandTimeout(Duration.ofMillis(redisTimeoutMs))
                        .build();
        LettuceConnectionFactory candidate =
                new AclLettuceConnectionFactory(
                        configuration,
                        clientConfiguration,
                        username,
                        password,
                        redisTimeoutMs);

        boolean initialized = false;
        try {
            candidate.afterPropertiesSet();
            initialized = true;
            RedisConnection connection = candidate.getConnection();
            try {
                String pong = connection.ping();
                if (!"PONG".equalsIgnoreCase(pong)) {
                    throw new IllegalStateException("Redis PING 未返回 PONG");
                }
            } finally {
                connection.close();
            }
            return candidate;
        } catch (Exception e) {
            if (initialized) {
                candidate.destroy();
            }
            throw e;
        }
    }

    /**
     * Spring Data Redis 2.1 没有 username 配置项。这里仅替换 Lettuce 客户端的
     * RedisURI，使它通过 AUTH username password 使用 Vault 动态 ACL 用户。
     */
    private static final class AclLettuceConnectionFactory
            extends LettuceConnectionFactory {

        private final RedisURI redisUri;

        private AclLettuceConnectionFactory(
                RedisStandaloneConfiguration configuration,
                LettuceClientConfiguration clientConfiguration,
                String username,
                String password,
                long timeoutMs) {
            super(configuration, clientConfiguration);
            this.redisUri = RedisURI.Builder
                    .redis(configuration.getHostName(), configuration.getPort())
                    .withAuthentication(username, password)
                    .withDatabase(configuration.getDatabase())
                    .withTimeout(Duration.ofMillis(timeoutMs))
                    .build();
        }

        @Override
        protected AbstractRedisClient createClient() {
            RedisClient client = RedisClient.create(redisUri);
            // 保持与 Spring Data Redis 2.1 的 RESP2 行为一致。
            client.setOptions(ClientOptions.builder()
                    .protocolVersion(ProtocolVersion.RESP2)
                    .build());
            return client;
        }
    }

    /** 创建新连接池，并在切换前真实建立一次数据库连接进行验证。 */
    private HikariDataSource createAndVerifyPool(Properties properties) throws Exception {
        String jdbcUrl = required(properties, "spring.datasource.url");
        String username = required(properties, "spring.datasource.username");
        String password = required(properties, "spring.datasource.password");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setPoolName("vault-mysql-" + poolNumber.incrementAndGet());
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setConnectionTimeout(connectionTimeoutMs);
        config.setValidationTimeout(validationTimeoutMs);
        config.setMaxLifetime(maxLifetimeMs);
        config.setInitializationFailTimeout(connectionTimeoutMs);

        HikariDataSource candidate = null;
        try {
            candidate = new HikariDataSource(config);
            try (Connection connection = candidate.getConnection()) {
                if (!connection.isValid(5)) {
                    throw new SQLException("使用 Vault 新凭据建立的数据库连接无效");
                }
            }
            return candidate;
        } catch (Exception e) {
            if (candidate != null) {
                candidate.close();
            }
            throw e;
        }
    }

    /** 新请求已经切走，只等待旧池中正在执行的事务结束。 */
    private void closeOldPoolAfterTransactions(HikariDataSource oldPool) {
        long deadline = System.currentTimeMillis() + drainTimeoutMs;

        try {
            while (System.currentTimeMillis() < deadline) {
                if (oldPool.getHikariPoolMXBean() == null
                        || oldPool.getHikariPoolMXBean().getActiveConnections() == 0) {
                    break;
                }
                TimeUnit.MILLISECONDS.sleep(500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            oldPool.close();
            log.info("旧 HikariCP 已关闭");
        }
    }

    private Properties readProperties() throws Exception {
        Path path = Paths.get(credentialsFile);
        Properties properties = new Properties();

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        return properties;
    }

    private String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Vault 配置文件缺少字段：" + key);
        }
        return value;
    }

    /**
     * 对外保持同一个 RedisConnectionFactory，实际请求转发到当前生效的工厂。
     */
    private static final class SwitchingRedisConnectionFactory
            implements RedisConnectionFactory {

        private final AtomicReference<LettuceConnectionFactory> activeFactory;

        private SwitchingRedisConnectionFactory(
                AtomicReference<LettuceConnectionFactory> activeFactory) {
            this.activeFactory = activeFactory;
        }

        private LettuceConnectionFactory delegate() {
            LettuceConnectionFactory factory = activeFactory.get();
            if (factory == null) {
                throw new IllegalStateException("当前没有可用的 Redis 连接工厂");
            }
            return factory;
        }

        @Override
        public RedisConnection getConnection() {
            return delegate().getConnection();
        }

        @Override
        public RedisClusterConnection getClusterConnection() {
            return delegate().getClusterConnection();
        }

        @Override
        public boolean getConvertPipelineAndTxResults() {
            return delegate().getConvertPipelineAndTxResults();
        }

        @Override
        public RedisSentinelConnection getSentinelConnection() {
            return delegate().getSentinelConnection();
        }

        @Override
        public DataAccessException translateExceptionIfPossible(RuntimeException ex) {
            return delegate().translateExceptionIfPossible(ex);
        }
    }

    @PreDestroy
    public void destroy() {
        oldPoolCloser.shutdownNow();

        HikariDataSource pool = activePool.getAndSet(null);
        if (pool != null) {
            pool.close();
        }
    }
}
