package org.dromara.common.social.wecom.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.social.wecom.client.WeComMessageClient;

/**
 * 企业微信消息工具类
 *
 * @author Lion Li
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WeComMessageUtils {

    private static WeComMessageClient CLIENT;

    static {
        try {
            CLIENT = SpringUtils.getBean(WeComMessageClient.class);
        } catch (Exception e) {
            log.warn("企业微信消息客户端未初始化，请检查配置");
        }
    }

    /**
     * 是否启用企业微信消息
     */
    public static boolean isEnabled() {
        return CLIENT != null;
    }

    /**
     * 发送文本消息
     *
     * @param userId  用户ID
     * @param content 消息内容
     * @return 消息ID
     */
    public static String sendTextMessage(Long userId, String content) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        return CLIENT.sendTextMessage(String.valueOf(userId), content);
    }

    /**
     * 发送文本消息给多个用户
     *
     * @param userIds 用户ID列表
     * @param content 消息内容
     * @return 消息ID
     */
    public static String sendTextMessage(java.util.List<Long> userIds, String content) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        String toUser = String.join("|", userIds.stream().map(String::valueOf).toArray(String[]::new));
        return CLIENT.sendTextMessage(toUser, content);
    }

    /**
     * 发送Markdown消息
     *
     * @param userId  用户ID
     * @param content Markdown内容
     * @return 消息ID
     */
    public static String sendMarkdownMessage(Long userId, String content) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        return CLIENT.sendMarkdownMessage(String.valueOf(userId), content);
    }

    /**
     * 发送Markdown消息给多个用户
     *
     * @param userIds 用户ID列表
     * @param content Markdown内容
     * @return 消息ID
     */
    public static String sendMarkdownMessage(java.util.List<Long> userIds, String content) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        String toUser = String.join("|", userIds.stream().map(String::valueOf).toArray(String[]::new));
        return CLIENT.sendMarkdownMessage(toUser, content);
    }

    /**
     * 发送图文消息
     *
     * @param userId      用户ID
     * @param title       标题
     * @param description 描述
     * @param url         跳转链接
     * @param picUrl      图片URL
     * @return 消息ID
     */
    public static String sendNewsMessage(Long userId, String title, String description, String url, String picUrl) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        return CLIENT.sendNewsMessage(String.valueOf(userId), title, description, url, picUrl);
    }

    /**
     * 发送模板卡片消息
     *
     * @param userId      用户ID
     * @param title       标题
     * @param description 描述
     * @return 消息ID
     */
    public static String sendTemplateCardMessage(Long userId, String title, String description) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        return CLIENT.sendTemplateCardMessage(String.valueOf(userId), title, description);
    }

    /**
     * 发送模板卡片消息给多个用户
     *
     * @param userIds     用户ID列表
     * @param title       标题
     * @param description 描述
     * @return 消息ID
     */
    public static String sendTemplateCardMessage(java.util.List<Long> userIds, String title, String description) {
        if (!isEnabled()) {
            log.warn("企业微信消息未启用");
            return null;
        }
        String toUser = String.join("|", userIds.stream().map(String::valueOf).toArray(String[]::new));
        return CLIENT.sendTemplateCardMessage(toUser, title, description);
    }

}
