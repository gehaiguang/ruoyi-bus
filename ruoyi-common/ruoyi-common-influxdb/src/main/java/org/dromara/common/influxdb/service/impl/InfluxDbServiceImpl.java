package org.dromara.common.influxdb.service.impl;

NEW_FILE_CODE
package org.dromara.common.influxdb.service.impl;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.influxdb.core.InfluxPoint;
import org.dromara.common.influxdb.service.IInfluxDbService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * InfluxDB 服务实现
 *
 * @author Lion Li
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "influx", name = "enabled", havingValue = "true")
public class InfluxDbServiceImpl implements IInfluxDbService {

    private final InfluxDBClient influxDBClient;
    private final WriteApi writeApi;
    private final QueryApi queryApi;

    /**
     * 写入单个数据点
     */
    @Override
    public void writePoint(InfluxPoint point) {
        try {
            Point influxPoint = buildPoint(point);
            writeApi.writePoint(influxPoint);
            log.debug("写入数据点成功: {}", point.getMeasurement());
        } catch (Exception e) {
            log.error("写入数据点失败: {}", e.getMessage(), e);
            throw new ServiceException("写入InfluxDB失败: " + e.getMessage());
        }
    }

    /**
     * 批量写入数据点
     */
    @Override
    public void batchWritePoints(List<InfluxPoint> points) {
        if (points == null || points.isEmpty()) {
            return;
        }

        try {
            List<Point> influxPoints = points.stream()
                .map(this::buildPoint)
                .collect(Collectors.toList());

            writeApi.writePoints(influxPoints);
            log.debug("批量写入数据点成功，数量: {}", points.size());
        } catch (Exception e) {
            log.error("批量写入数据点失败: {}", e.getMessage(), e);
            throw new ServiceException("批量写入InfluxDB失败: " + e.getMessage());
        }
    }

    /**
     * 写入数据点（简化版）
     */
    @Override
    public void writePoint(String measurement, Map<String, String> tags, Map<String, Object> fields) {
        InfluxPoint point = new InfluxPoint()
            .setMeasurement(measurement)
            .setTags(tags != null ? tags : Map.of())
            .setFields(fields != null ? fields : Map.of())
            .time(Instant.now(), WritePrecision.MS);

        writePoint(point);
    }

    /**
     * 执行 Flux 查询
     */
    @Override
    public List<FluxTable> query(String fluxQuery) {
        try {
            log.debug("执行Flux查询: {}", fluxQuery);
            return queryApi.query(fluxQuery);
        } catch (Exception e) {
            log.error("Flux查询失败: {}", e.getMessage(), e);
            throw new ServiceException("InfluxDB查询失败: " + e.getMessage());
        }
    }

    /**
     * 执行 Flux 查询并返回记录
     */
    @Override
    public List<FluxRecord> queryRecords(String fluxQuery) {
        try {
            log.debug("执行Flux查询: {}", fluxQuery);
            return queryApi.query(fluxQuery).stream()
                .flatMap(table -> table.getRecords().stream())
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Flux查询失败: {}", e.getMessage(), e);
            throw new ServiceException("InfluxDB查询失败: " + e.getMessage());
        }
    }

    /**
     * 删除数据
     */
    @Override
    public void deleteData(String start, String stop, String predicate) {
        try {
            influxDBClient.getDeleteApi()
                .delete(Instant.parse(start), Instant.parse(stop), predicate);
            log.info("删除数据成功: {} - {}, predicate: {}", start, stop, predicate);
        } catch (Exception e) {
            log.error("删除数据失败: {}", e.getMessage(), e);
            throw new ServiceException("InfluxDB删除数据失败: " + e.getMessage());
        }
    }

    /**
     * 检查连接是否正常
     */
    @Override
    public boolean ping() {
        try {
            return influxDBClient.ping();
        } catch (Exception e) {
            log.error("InfluxDB ping失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 构建 InfluxDB Point
     */
    private Point buildPoint(InfluxPoint point) {
        Point p = Point.measurement(point.getMeasurement());

        // 添加标签
        if (point.getTags() != null) {
            point.getTags().forEach(p::addTag);
        }

        // 添加字段
        if (point.getFields() != null) {
            point.getFields().forEach((key, value) -> {
                if (value instanceof Integer) {
                    p.addField(key, (Integer) value);
                } else if (value instanceof Long) {
                    p.addField(key, (Long) value);
                } else if (value instanceof Double) {
                    p.addField(key, (Double) value);
                } else if (value instanceof Boolean) {
                    p.addField(key, (Boolean) value);
                } else {
                    p.addField(key, value.toString());
                }
            });
        }

        // 设置时间
        if (point.getTime() != null) {
            p.time(point.getTime(), point.getPrecision());
        }

        return p;
    }

}
