package org.dromara.common.map.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 地图服务配置属性
 *
 * @author Lion Li
 */
@Data
@Component
@ConfigurationProperties(prefix = "map")
public class MapProperties {

    /**
     * 地图服务商：gaode（高德）、baidu（百度）、tencent（腾讯）
     */
    private String provider = "gaode";

    /**
     * 高德地图配置
     */
    private GaodeConfig gaode = new GaodeConfig();

    /**
     * 百度地图配置
     */
    private BaiduConfig baidu = new BaiduConfig();

    @Data
    public static class GaodeConfig {
        /**
         * 高德地图 Web 服务 Key
         */
        private String key = "";

        /**
         * 连接超时时间（毫秒）
         */
        private int timeout = 5000;
    }

    @Data
    public static class BaiduConfig {
        /**
         * 百度地图 AK
         */
        private String ak = "";

        /**
         * 连接超时时间（毫秒）
         */
        private int timeout = 5000;
    }
}
