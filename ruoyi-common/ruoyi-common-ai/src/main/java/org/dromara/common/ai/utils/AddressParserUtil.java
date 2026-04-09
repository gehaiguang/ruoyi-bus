package org.dromara.common.ai.utils;

import lombok.RequiredArgsConstructor;
import org.dromara.common.ai.service.IAiService;
import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.json.utils.JsonUtils;

import java.util.Map;

/**
 * AI 地址解析工具类
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
public class AddressParserUtil {

    private static IAiService aiService;

    static {
        try {
            aiService = SpringUtils.getBean(IAiService.class);
        } catch (Exception e) {
            // 如果未配置 AI 模块，则不启用
        }
    }

    /**
     * 智能解析非结构化地址
     *
     * @param addressText 例如："北京市朝阳区建国路100号张三收 13800138000"
     * @return 结构化地址对象
     */
    public static ParsedAddress parse(String addressText) {
        if (aiService == null || addressText == null) {
            return null;
        }

        String schema = "{\"province\": \"省\", \"city\": \"市\", \"district\": \"区\", \"detail\": \"详细地址\", \"name\": \"姓名\", \"phone\": \"电话\"}";

        try {
            String jsonStr = aiService.extractJson(addressText, schema.toString());
            if (jsonStr != null) {
                return JsonUtils.parseObject(jsonStr, ParsedAddress.class);
            }
        } catch (Exception e) {
            // 解析失败返回 null
        }
        return null;
    }

    /**
     * 解析结果对象
     */
    @lombok.Data
    public static class ParsedAddress {
        private String province;
        private String city;
        private String district;
        private String detail;
        private String name;
        private String phone;
    }
}
