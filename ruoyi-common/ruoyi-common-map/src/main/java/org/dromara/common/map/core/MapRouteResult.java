package org.dromara.common.map.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 地图路径规划结果
 *
 * @author Lion Li
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MapRouteResult {

    /**
     * 距离（米）
     */
    private Long distance;

    /**
     * 预计时长（秒）
     */
    private Long duration;

    /**
     * 距离（公里）
     */
    public BigDecimal getDistanceKm() {
        return distance == null ? BigDecimal.ZERO :
            new BigDecimal(distance).divide(new BigDecimal(1000), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 时长（分钟）
     */
    public Integer getDurationMin() {
        return duration == null ? 0 : (int) (duration / 60);
    }
}
