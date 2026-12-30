package me.chanjar.weixin.channel.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 获取微信推送服务器 IP 列表响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/channels/api/basic/api_getcallbackip.html">获取微信推送服务器IP</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CallbackIpResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 微信推送服务器 IP 地址列表
   */
  @JsonProperty("ip_list")
  private List<String> ipList;
}
