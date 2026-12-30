package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 微信开放平台查询 API 调用额度返回结果.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/oplatform/openApi/openapi/api_getapiquota.html">查询API调用额度</a></p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenApiQuotaResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 额度详情.
   */
  @SerializedName("quota")
  private Quota quota;

  /**
   * 普通调用频率限制.
   */
  @SerializedName("rate_limit")
  private RateLimit rateLimit;

  /**
   * 代调用频率限制.
   */
  @SerializedName("component_rate_limit")
  private RateLimit componentRateLimit;

  /**
   * 额度详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  public static class Quota implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当天该账号可调用该接口的次数.
     */
    @SerializedName("daily_limit")
    private Long dailyLimit;

    /**
     * 当天已经调用的次数.
     */
    @SerializedName("used")
    private Long used;

    /**
     * 当天剩余调用次数.
     */
    @SerializedName("remain")
    private Long remain;

    @Override
    public String toString() {
      return "Quota(dailyLimit=" + dailyLimit + ", used=" + used + ", remain=" + remain + ")";
    }
  }

  /**
   * 调用频率限制信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  public static class RateLimit implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 周期内可调用数量（单位：次）.
     */
    @SerializedName("call_count")
    private Long callCount;

    /**
     * 更新周期（单位：秒）.
     */
    @SerializedName("refresh_second")
    private Long refreshSecond;

    @Override
    public String toString() {
      return "RateLimit(callCount=" + callCount + ", refreshSecond=" + refreshSecond + ")";
    }
  }

  @Override
  public String toString() {
    return "WxOpenApiQuotaResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", quota=" + quota
      + ", rateLimit=" + rateLimit
      + ", componentRateLimit=" + componentRateLimit + ")";
  }
}
