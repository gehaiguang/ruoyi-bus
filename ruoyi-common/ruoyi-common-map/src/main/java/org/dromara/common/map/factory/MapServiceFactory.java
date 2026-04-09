package org.dromara.common.map.factory;

import lombok.RequiredArgsConstructor;
import org.dromara.common.map.config.MapProperties;
import org.dromara.common.map.service.IMapService;
import org.dromara.common.map.service.GaodeMapServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 地图服务工厂配置
 *
 * @author Lion Li
 */
@Configuration
@RequiredArgsConstructor
public class MapServiceFactory {

    private final MapProperties properties;
    private final GaodeMapServiceImpl gaodeMapService;

    /**
     * 根据配置返回对应的地图服务实现
     */
    @Bean
    public IMapService mapService() {
        String provider = properties.getProvider();

        if ("gaode".equalsIgnoreCase(provider)) {
            return gaodeMapService;
        } else if ("baidu".equalsIgnoreCase(provider)) {
            // TODO: 实现百度地图服务
            // return baiduMapService;
            throw new UnsupportedOperationException("百度地图暂未实现");
        } else {
            throw new IllegalArgumentException("不支持的地图服务商: " + provider);
        }
    }
}
