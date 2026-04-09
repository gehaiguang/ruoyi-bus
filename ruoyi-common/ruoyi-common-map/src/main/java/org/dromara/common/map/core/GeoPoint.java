package org.dromara.common.map.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 地理坐标点
 *
 * @author Lion Li
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeoPoint {

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 格式化坐标：lon,lat
     */
    public String format() {
        return longitude + "," + latitude;
    }
}
