package org.dromara.common.influxdb;

NEW_FILE_CODE
package org.dromara.common.influxdb.service;

import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import org.dromara.common.influxdb.core.InfluxPoint;

import java.util.List;
import java.util.Map;

/**
 * InfluxDB 服务接口
 *
 * @author Lion Li
 */
public interface IInfluxDbService {

    /**
     * 写入单个数据点
     *
     * @param point 数据点
     */
    void writePoint(InfluxPoint point);

    /**
     * 批量写入数据点
     *
     * @param points 数据点列表
     */
    void batchWritePoints(List<InfluxPoint> points);

    /**
     * 写入数据点（简化版）
     *
     * @param measurement 测量名称
     * @param tags        标签
     * @param fields      字段
     */
    void writePoint(String measurement, Map<String, String> tags, Map<String, Object> fields);

    /**
     * 执行 Flux 查询
     *
     * @param fluxQuery Flux 查询语句
     * @return 查询结果表
     */
    List<FluxTable> query(String fluxQuery);

    /**
     * 执行 Flux 查询并返回记录
     *
     * @param fluxQuery Flux 查询语句
     * @return 查询记录列表
     */
    List<FluxRecord> queryRecords(String fluxQuery);

    /**
     * 删除数据
     *
     * @param start     开始时间
     * @param stop      结束时间
     * @param predicate 删除条件（如：_measurement="sensor"）
     */
    void deleteData(String start, String stop, String predicate);

    /**
     * 检查连接是否正常
     *
     * @return true=正常
     */
    boolean ping();

}
