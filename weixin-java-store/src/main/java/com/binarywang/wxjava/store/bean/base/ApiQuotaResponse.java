package com.binarywang.wxjava.store.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 查询 API 调用额度响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_getapiquota.html">查询API调用额度</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ApiQuotaResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * quota 详情
   */
  @JsonProperty("quota")
  private Quota quota;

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
   * 每日调用额度详情
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class Quota implements Serializable {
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
   * 调用频率限制
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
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
