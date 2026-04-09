package org.dromara.common.influxdb.config;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.InfluxDBClientOptions;
import com.influxdb.client.write.api.WriteApi;
import com.influxdb.client.write.api.WriteOptions;
import com.influxdb.client.QueryApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.influxdb.InfluxDbProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * InfluxDB 配置类
 *
 * @author Lion Li
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "influx", name = "enabled", havingValue = "true")
public class InfluxDbConfig {

    private final InfluxDbProperties properties;

    @Bean
    public InfluxDBClient influxDBClient() {
        try {
            InfluxDBClientOptions options = InfluxDBClientOptions.builder()
                .url(properties.getUrl())
                .authenticateToken(properties.getToken().toCharArray())
                .org(properties.getOrg())
                .bucket(properties.getBucket())
                .connectionTimeout(properties.getConnectTimeout(), TimeUnit.MILLISECONDS)
                .readTimeout(properties.getReadTimeout(), TimeUnit.MILLISECONDS)
                .writeTimeout(properties.getWriteTimeout(), TimeUnit.MILLISECONDS)
                .build();

            InfluxDBClient client = InfluxDBClientFactory.create(options);

            // 测试连接
            client.ping();
            log.info("InfluxDB 连接成功: {}", properties.getUrl());

            return client;
        } catch (Exception e) {
            log.error("InfluxDB 连接失败: {}", e.getMessage(), e);
            throw new RuntimeException("InfluxDB 初始化失败", e);
        }
    }

    @Bean
    public WriteApi writeApi(InfluxDBClient client) {
        WriteOptions writeOptions = WriteOptions.builder()
            .batchSize(1000)
            .flushInterval(1000)
            .retryInterval(properties.getRetryInterval())
            .maxRetries(properties.getMaxRetries())
            .backoffMultiplier(2)
            .build();

        return client.getWriteApi(writeOptions);
    }

    @Bean
    public QueryApi queryApi(InfluxDBClient client) {
        return client.getQueryApi();
    }

}
