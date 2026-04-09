package org.dromara.common.ai.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.ai.config.AiProperties;
import org.dromara.common.ai.service.IAiService;
import org.dromara.common.json.utils.JsonUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 通义千问 AI 服务实现
 *
 * @author Lion Li
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QwenAiServiceImpl implements IAiService {

    private final AiProperties properties;
    private static final String QWEN_API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

    @Override
    public String chat(String prompt) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", properties.getQwen().getModel());

            Map<String, Object> input = new HashMap<>();
            input.put("messages", new Object[]{
                new HashMap<String, String>() {{
                    put("role", "user");
                    put("content", prompt);
                }}
            });
            body.put("input", input);

            String jsonBody = JsonUtils.toJsonString(body);

            log.debug("调用通义千问API: {}", jsonBody);

            HttpResponse response = HttpRequest.post(QWEN_API_URL)
                .header("Authorization", "Bearer " + properties.getQwen().getApiKey())
                .header("Content-Type", "application/json")
                .body(jsonBody)
                .timeout(properties.getQwen().getTimeout())
                .execute();

            if (response.isOk()) {
                Map<String, Object> result = JsonUtils.parseMap(response.body());
                Map<String, Object> output = (Map<String, Object>) result.get("output");
                if (output != null) {
                    return (String) output.get("text");
                }
            } else {
                log.error("通义千问调用失败: {}", response.body());
            }
        } catch (Exception e) {
            log.error("调用通义千问API异常", e);
        }
        return null;
    }

    @Override
    public String extractJson(String content, String schema) {
        String prompt = String.format(
            "请从以下文本中提取信息，并严格按照给定的 JSON 格式返回，不要包含任何 Markdown 标记或额外解释。\n\n" +
            "期望格式: %s\n\n" +
            "文本内容: %s",
            schema, content
        );

        String result = chat(prompt);
        if (result != null) {
            // 清理可能存在的 Markdown 代码块标记
            result = result.replace("", "").trim();
        }
        return result;
    }
}
