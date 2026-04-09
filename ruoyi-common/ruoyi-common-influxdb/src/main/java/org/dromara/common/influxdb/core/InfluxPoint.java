package org.dromara.common.influxdb.core;

NEW_FILE_CODE
package org.dromara.common.influxdb.core;

import com.influxdb.client.domain.WritePrecision;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * InfluxDB 数据点
 *
 * @author Lion Li
 */
@Data
@Accessors(chain = true)
public class InfluxPoint {

    /**
     * 测量名称（表名）
     */
    private String measurement;

    /**
     * 标签（索引字段）
     */
    private Map<String, String> tags = new HashMap<>();

    /**
     * 字段（数据字段）
     */
    private Map<String, Object> fields = new HashMap<>();

    /**
     * 时间戳
     */
    private Instant time;

    /**
     * 时间精度
     */
    private WritePrecision precision = WritePrecision.MS;

    /**
     * 添加标签
     */
    public InfluxPoint addTag(String key, String value) {
        this.tags.put(key, value);
        return this;
    }

    /**
     * 添加字段
     */
    public InfluxPoint addField(String key, Object value) {
        this.fields.put(key, value);
        return this;
    }

    /**
     * 设置时间
     */
    public InfluxPoint time(Instant time, WritePrecision precision) {
        this.time = time;
        this.precision = precision;
        return this;
    }

}
