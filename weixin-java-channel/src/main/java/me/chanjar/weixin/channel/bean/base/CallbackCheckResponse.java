package me.chanjar.weixin.channel.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 网络通信检测响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/channels/api/basic/api_callbackcheck.html">网络通信检测</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CallbackCheckResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * DNS 解析结果列表
   */
  @JsonProperty("dns")
  private List<DnsInfo> dns;

  /**
   * PING 检测结果列表
   */
  @JsonProperty("ping")
  private List<PingInfo> ping;

  /**
   * DNS 解析结果项.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class DnsInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 解析出来的 ip
     */
    @JsonProperty("ip")
    private String ip;

    /**
     * ip 对应的运营商
     */
    @JsonProperty("real_operator")
    private String realOperator;
  }

  /**
   * PING 检测结果项.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class PingInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ping 的 ip
     */
    @JsonProperty("ip")
    private String ip;

    /**
     * ping 源头运营商
     */
    @JsonProperty("from_operator")
    private String fromOperator;

    /**
     * ping 丢包率（0% 或 100%）
     */
    @JsonProperty("package_loss")
    private String packageLoss;

    /**
     * 耗时
     */
    @JsonProperty("time")
    private String time;
  }
}
