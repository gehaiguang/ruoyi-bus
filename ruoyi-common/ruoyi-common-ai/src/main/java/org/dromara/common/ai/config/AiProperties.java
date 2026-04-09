package org.dromara.common.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 服务配置属性
 *
 * @author Lion Li
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    /**
     * AI 服务商：qwen（通义千问）、ernie（文心一言）
     */
    private String provider = "qwen";

    /**
     * 通义千问配置
     */
    private QwenConfig qwen = new QwenConfig();

    @Data
    public static class QwenConfig {
        /**
         * API Key
         */
        private String apiKey = "";

        /**
         * 模型名称（如 qwen-turbo, qwen-plus）
         */
        private String model = "qwen-turbo";

        /**
         * 超时时间（毫秒）
         */
        private int timeout = 10000;
    }
}
