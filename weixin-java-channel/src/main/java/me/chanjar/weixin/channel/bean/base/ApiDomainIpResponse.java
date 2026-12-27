package me.chanjar.weixin.channel.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 微信 API 服务器 IP 列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ApiDomainIpResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /** IP 地址或网段。 */
  @JsonProperty("ip_list")
  private List<String> ipList;
}
