package org.dromara.common.ai.service;

/**
 * AI 服务通用接口
 *
 * @author Lion Li
 */
public interface IAiService {

    /**
     * 发送 prompt 并获取文本回复
     *
     * @param prompt 提示词
     * @return AI 回复内容
     */
    String chat(String prompt);

    /**
     * 结构化提取信息（返回 JSON 字符串）
     *
     * @param content 待提取内容的文本
     * @param schema  期望的 JSON 结构描述
     * @return JSON 字符串
     */
    String extractJson(String content, String schema);
}
