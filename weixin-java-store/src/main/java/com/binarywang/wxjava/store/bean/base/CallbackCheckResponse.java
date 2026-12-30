package com.binarywang.wxjava.store.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 网络通信检测响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_callbackcheck.html">网络通信检测</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CallbackCheckResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * DNS 解析结果列表
   */
  @JsonProperty("dns")
  private List<DnsResult> dns;

  /**
   * PING 检测结果列表
   */
  @JsonProperty("ping")
  private List<PingResult> ping;

  /**
   * DNS 解析结果项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DnsResult implements Serializable {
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
   * PING 检测结果项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PingResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ping 的 ip
     */
    @JsonProperty("ip")
    private String ip;

    /**
     * ping 的源头运营商
     */
    @JsonProperty("from_operator")
    private String fromOperator;

    /**
     * ping 丢包率（如 0% 或 100%）
     */
    @JsonProperty("package_loss")
    private String packageLoss;

    /**
     * ping 耗时（官方返回示例字段，如 23.079ms）
     */
    @JsonProperty("time")
    private String time;
  }
}
