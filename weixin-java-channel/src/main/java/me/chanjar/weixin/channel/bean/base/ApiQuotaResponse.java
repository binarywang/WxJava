package me.chanjar.weixin.channel.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 查询 API 调用额度响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/channels/api/basic/api_getapiquota.html">查询API调用额度</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ApiQuotaResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * quota 详情
   */
  @JsonProperty("quota")
  private QuotaDetail quota;

  /**
   * 普通调用频率限制
   */
  @JsonProperty("rate_limit")
  private RateLimit rateLimit;

  /**
   * 代调用频率限制
   */
  @JsonProperty("component_rate_limit")
  private RateLimit componentRateLimit;

  /**
   * quota 详情.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class QuotaDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当天该账号可调用该接口的次数
     */
    @JsonProperty("daily_limit")
    private Long dailyLimit;

    /**
     * 当天已经调用的次数
     */
    @JsonProperty("used")
    private Long used;

    /**
     * 当天剩余调用次数
     */
    @JsonProperty("remain")
    private Long remain;
  }

  /**
   * 频率限制.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class RateLimit implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 周期内可调用数量，单位：次
     */
    @JsonProperty("call_count")
    private Long callCount;

    /**
     * 更新周期，单位：秒
     */
    @JsonProperty("refresh_second")
    private Long refreshSecond;
  }
}
