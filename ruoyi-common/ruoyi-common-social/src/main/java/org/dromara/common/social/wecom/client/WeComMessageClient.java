package org.dromara.common.social.wecom.client;

NEW_FILE_CODE
package org.dromara.common.social.wecom.client;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.social.wecom.config.WeComMessageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 企业微信消息客户端
 *
 * @author Lion Li
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "wecom.message", name = "enabled", havingValue = "true")
public class WeComMessageClient {

    private final WeComMessageProperties properties;

    /**
     * Access Token 缓存
     */
    private static final Map<String, TokenCache> TOKEN_CACHE = new ConcurrentHashMap<>();

    /**
     * 获取 Access Token
     *
     * @return Access Token
     */
    public String getAccessToken() {
        String cacheKey = properties.getCorpId() + ":" + properties.getAgentId();
        TokenCache tokenCache = TOKEN_CACHE.get(cacheKey);

        // 检查缓存是否有效（提前5分钟刷新）
        if (tokenCache != null && !tokenCache.isExpired()) {
            return tokenCache.getAccessToken();
        }

        // 请求新的 Access Token
        String url = String.format("https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s",
            properties.getCorpId(), properties.getCorpSecret());

        try {
            HttpResponse response = HttpRequest.get(url).execute();
            JSONObject result = JSONObject.parseObject(response.body());

            if (result.getIntValue("errcode") != 0) {
                throw new ServiceException("获取企业微信Access Token失败: " + result.getString("errmsg"));
            }

            String accessToken = result.getString("access_token");
            int expiresIn = result.getIntValue("expires_in");

            // 缓存 Token
            TOKEN_CACHE.put(cacheKey, new TokenCache(accessToken, System.currentTimeMillis() + (expiresIn - 300) * 1000L));

            log.debug("获取企业微信Access Token成功");
            return accessToken;
        } catch (Exception e) {
            log.error("获取企业微信Access Token异常", e);
            throw new ServiceException("获取企业微信Access Token异常: " + e.getMessage());
        }
    }

    /**
     * 发送文本消息
     *
     * @param toUser  接收用户ID列表（多个用|分隔）
     * @param content 消息内容
     * @return 消息ID
     */
    public String sendTextMessage(String toUser, String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("touser", toUser);
        message.put("msgtype", "text");
        message.put("agentid", properties.getAgentId());

        Map<String, String> text = new HashMap<>();
        text.put("content", content);
        message.put("text", text);

        return sendMessage(message);
    }

    /**
     * 发送Markdown消息
     *
     * @param toUser  接收用户ID列表（多个用|分隔）
     * @param content Markdown内容
     * @return 消息ID
     */
    public String sendMarkdownMessage(String toUser, String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("touser", toUser);
        message.put("msgtype", "markdown");
        message.put("agentid", properties.getAgentId());

        Map<String, String> markdown = new HashMap<>();
        markdown.put("content", content);
        message.put("markdown", markdown);

        return sendMessage(message);
    }

    /**
     * 发送图文消息
     *
     * @param toUser      接收用户ID列表（多个用|分隔）
     * @param title       标题
     * @param description 描述
     * @param url         跳转链接
     * @param picUrl      图片URL
     * @return 消息ID
     */
    public String sendNewsMessage(String toUser, String title, String description, String url, String picUrl) {
        Map<String, Object> message = new HashMap<>();
        message.put("touser", toUser);
        message.put("msgtype", "news");
        message.put("agentid", properties.getAgentId());

        Map<String, Object> news = new HashMap<>();
        java.util.List<Map<String, String>> articles = new java.util.ArrayList<>();

        Map<String, String> article = new HashMap<>();
        article.put("title", title);
        article.put("description", description);
        article.put("url", url);
        article.put("picurl", picUrl);
        articles.add(article);

        news.put("articles", articles);
        message.put("news", news);

        return sendMessage(message);
    }

    /**
     * 发送模板卡片消息（文本通知型）
     *
     * @param toUser      接收用户ID列表（多个用|分隔）
     * @param title       标题
     * @param description 描述
     * @return 消息ID
     */
    public String sendTemplateCardMessage(String toUser, String title, String description) {
        Map<String, Object> message = new HashMap<>();
        message.put("touser", toUser);
        message.put("msgtype", "template_card");
        message.put("agentid", properties.getAgentId());

        Map<String, Object> templateCard = new HashMap<>();
        templateCard.put("card_type", "text_notice");

        Map<String, Object> mainTitle = new HashMap<>();
        mainTitle.put("title", title);
        mainTitle.put("desc", description);
        templateCard.put("main_title", mainTitle);

        message.put("template_card", templateCard);

        return sendMessage(message);
    }

    /**
     * 发送消息
     *
     * @param message 消息体
     * @return 消息ID
     */
    private String sendMessage(Map<String, Object> message) {
        String accessToken = getAccessToken();
        String url = "https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token=" + accessToken;

        try {
            String jsonBody = JsonUtils.toJsonString(message);
            log.debug("发送企业微信消息: {}", jsonBody);

            HttpResponse response = HttpRequest.post(url)
                .body(jsonBody)
                .execute();

            JSONObject result = JSONObject.parseObject(response.body());

            if (result.getIntValue("errcode") != 0) {
                throw new ServiceException("发送企业微信消息失败: " + result.getString("errmsg"));
            }

            String msgId = result.getString("msgid");
            log.debug("企业微信消息发送成功，msgid: {}", msgId);
            return msgId;
        } catch (Exception e) {
            log.error("发送企业微信消息异常", e);
            throw new ServiceException("发送企业微信消息异常: " + e.getMessage());
        }
    }

    /**
     * Token 缓存
     */
    private static class TokenCache {
        private final String accessToken;
        private final long expireTime;

        public TokenCache(String accessToken, long expireTime) {
            this.accessToken = accessToken;
            this.expireTime = expireTime;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

}
