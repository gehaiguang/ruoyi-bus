package org.dromara.common.influxdb;

NEW_FILE_CODE
package org.dromara.common.influxdb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * InfluxDB 配置属性
 *
 * @author Lion Li
 */
@Data
@Component
@ConfigurationProperties(prefix = "influx")
public class InfluxDbProperties {

    /**
     * InfluxDB 服务器地址
     */
    private String url = "http://localhost:8086";

    /**
     * Token 认证（InfluxDB 2.x）
     */
    private String token;

    /**
     * 用户名（InfluxDB 1.x，可选）
     */
    private String username;

    /**
     * 密码（InfluxDB 1.x，可选）
     */
    private String password;

    /**
     * 组织名称
     */
    private String org;

    /**
     * 默认 Bucket
     */
    private String bucket;

    /**
     * 连接超时时间（毫秒）
     */
    private int connectTimeout = 5000;

    /**
     * 读取超时时间（毫秒）
     */
    private int readTimeout = 10000;

    /**
     * 写入超时时间（毫秒）
     */
    private int writeTimeout = 10000;

    /**
     * 是否启用
     */
    private boolean enabled = false;

    /**
     * 最大重试次数
     */
    private int maxRetries = 3;

    /**
     * 重试间隔（毫秒）
     */
    private int retryInterval = 1000;

}
