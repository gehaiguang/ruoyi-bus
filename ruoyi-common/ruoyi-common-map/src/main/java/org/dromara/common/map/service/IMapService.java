package org.dromara.common.map.service;

import org.dromara.common.map.core.GeoPoint;
import org.dromara.common.map.core.MapRouteResult;

import java.math.BigDecimal;

/**
 * 地图服务通用接口
 *
 * @author Lion Li
 */
public interface IMapService {

    /**
     * 路径规划：获取距离和时长
     *
     * @param startLon 起点经度
     * @param startLat 起点纬度
     * @param endLon   终点经度
     * @param endLat   终点纬度
     * @return 路径信息
     */
    MapRouteResult getRouteDistance(BigDecimal startLon, BigDecimal startLat,
                                    BigDecimal endLon, BigDecimal endLat);

    /**
     * 地理编码：地址转坐标
     *
     * @param address 地址
     * @return 坐标点
     */
    GeoPoint geocode(String address);

    /**
     * 逆地理编码：坐标转地址
     *
     * @param lon 经度
     * @param lat 纬度
     * @return 地址描述
     */
    String reverseGeocode(BigDecimal lon, BigDecimal lat);
}
