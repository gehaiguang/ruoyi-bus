package org.dromara.common.social.wecom.config;

NEW_FILE_CODE
package org.dromara.common.social.wecom.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 企业微信消息配置属性
 *
 * @author Lion Li
 */
@Data
@Component
@ConfigurationProperties(prefix = "wecom.message")
public class WeComMessageProperties {

    /**
     * 是否启用企业微信消息
     */
    private boolean enabled = false;

    /**
     * 企业ID
     */
    private String corpId;

    /**
     * 应用密钥
     */
    private String corpSecret;

    /**
     * 应用ID
     */
    private Integer agentId;

    /**
     * Token（用于接收消息回调，可选）
     */
    private String token;

    /**
     * EncodingAESKey（用于接收消息回调，可选）
     */
    private String encodingAesKey;

}
