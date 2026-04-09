package org.dromara.common.map.service;

import cn.hutool.http.HttpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.map.config.MapProperties;
import org.dromara.common.map.core.GeoPoint;
import org.dromara.common.map.core.MapRouteResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 高德地图服务实现
 *
 * @author Lion Li
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GaodeMapServiceImpl implements IMapService {

    private final MapProperties properties;

    private static final String GAODE_ROUTE_URL = "https://restapi.amap.com/v3/direction/driving";
    private static final String GAODE_GEOCODE_URL = "https://restapi.amap.com/v3/geocode/geo";
    private static final String GAODE_REGEOCODE_URL = "https://restapi.amap.com/v3/geocode/regeo";

    @Override
    public MapRouteResult getRouteDistance(BigDecimal startLon, BigDecimal startLat,
                                           BigDecimal endLon, BigDecimal endLat) {
        try {
            String origin = startLon + "," + startLat;
            String destination = endLon + "," + endLat;

            String url = GAODE_ROUTE_URL +
                "?origin=" + origin +
                "&destination=" + destination +
                "&key=" + properties.getGaode().getKey() +
                "&extensions=all";

            log.debug("调用高德路径规划API: {}", url);
            String result = HttpUtil.get(url, properties.getGaode().getTimeout());

            // ✅ 使用 JsonUtils 解析 JSON
            Map<String, Object> jsonMap = JsonUtils.parseMap(result);

            if ("1".equals(jsonMap.get("status"))) {
                Map<String, Object> route = (Map<String, Object>) jsonMap.get("route");
                if (route != null && route.get("paths") != null) {
                    java.util.List<Map<String, Object>> paths =
                        (java.util.List<Map<String, Object>>) route.get("paths");

                    if (!paths.isEmpty()) {
                        Map<String, Object> path = paths.get(0);

                        // ✅ 安全转换数值类型
                        Long distance = convertToLong(path.get("distance"));
                        Long duration = convertToLong(path.get("duration"));

                        log.info("高德路径规划成功 - 距离: {}米, 时长: {}秒", distance, duration);
                        return MapRouteResult.builder()
                            .distance(distance)
                            .duration(duration)
                            .build();
                    }
                }
            } else {
                log.error("高德路径规划失败: {}", jsonMap.get("info"));
            }
        } catch (Exception e) {
            log.error("调用高德路径规划API异常", e);
        }

        return MapRouteResult.builder().distance(0L).duration(0L).build();
    }

    @Override
    public GeoPoint geocode(String address) {
        try {
            String url = GAODE_GEOCODE_URL +
                "?address=" + address +
                "&key=" + properties.getGaode().getKey();

            log.debug("调用高德地理编码API: {}", url);
            String result = HttpUtil.get(url, properties.getGaode().getTimeout());

            // ✅ 使用 JsonUtils 解析 JSON
            Map<String, Object> jsonMap = JsonUtils.parseMap(result);

            if ("1".equals(jsonMap.get("status"))) {
                java.util.List<Map<String, Object>> geocodes =
                    (java.util.List<Map<String, Object>>) jsonMap.get("geocodes");

                if (geocodes != null && !geocodes.isEmpty()) {
                    Map<String, Object> geocode = geocodes.get(0);
                    String location = (String) geocode.get("location");

                    if (location != null && location.contains(",")) {
                        String[] coords = location.split(",");
                        BigDecimal lon = new BigDecimal(coords[0]);
                        BigDecimal lat = new BigDecimal(coords[1]);

                        log.info("高德地理编码成功: {} -> ({}, {})", address, lon, lat);
                        return GeoPoint.builder().longitude(lon).latitude(lat).build();
                    }
                }
            } else {
                log.error("高德地理编码失败: {}", jsonMap.get("info"));
            }
        } catch (Exception e) {
            log.error("调用高德地理编码API异常", e);
        }

        return null;
    }

    @Override
    public String reverseGeocode(BigDecimal lon, BigDecimal lat) {
        try {
            String location = lon + "," + lat;
            String url = GAODE_REGEOCODE_URL +
                "?location=" + location +
                "&key=" + properties.getGaode().getKey() +
                "&extensions=base";

            log.debug("调用高德逆地理编码API: {}", url);
            String result = HttpUtil.get(url, properties.getGaode().getTimeout());

            // ✅ 使用 JsonUtils 解析 JSON
            Map<String, Object> jsonMap = JsonUtils.parseMap(result);

            if ("1".equals(jsonMap.get("status"))) {
                Map<String, Object> regeocode = (Map<String, Object>) jsonMap.get("regeocode");
                if (regeocode != null) {
                    String formattedAddress = (String) regeocode.get("formatted_address");
                    log.info("高德逆地理编码成功: ({}, {}) -> {}", lon, lat, formattedAddress);
                    return formattedAddress;
                }
            } else {
                log.error("高德逆地理编码失败: {}", jsonMap.get("info"));
            }
        } catch (Exception e) {
            log.error("调用高德逆地理编码API异常", e);
        }

        return null;
    }

    /**
     * 安全转换为 Long 类型
     */
    private Long convertToLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            log.warn("无法转换数值: {}", value);
            return 0L;
        }
    }
}
