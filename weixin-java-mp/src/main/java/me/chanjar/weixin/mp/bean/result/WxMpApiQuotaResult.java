package me.chanjar.weixin.mp.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 查询 API 调用额度返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/apimanage/api_getapiquota.html">查询API调用额度</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpApiQuotaResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 返回码
   */
  @SerializedName("errcode")
  private Integer errcode;

  /**
   * 错误信息
   */
  @SerializedName("errmsg")
  private String errmsg;

  /**
   * quota 详情
   */
  @SerializedName("quota")
  private QuotaDetail quota;

  /**
   * 普通调用频率限制
   */
  @SerializedName("rate_limit")
  private RateLimit rateLimit;

  /**
   * 代调用频率限制
   */
  @SerializedName("component_rate_limit")
  private RateLimit componentRateLimit;

  public static WxMpApiQuotaResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpApiQuotaResult.class);
  }

  /**
   * quota 详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class QuotaDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当天该账号可调用该接口的次数
     */
    @SerializedName("daily_limit")
    private Long dailyLimit;

    /**
     * 当天已经调用的次数
     */
    @SerializedName("used")
    private Long used;

    /**
     * 当天剩余调用次数
     */
    @SerializedName("remain")
    private Long remain;
  }

  /**
   * 频率限制.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class RateLimit implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 周期内可调用数量，单位：次
     */
    @SerializedName("call_count")
    private Long callCount;

    /**
     * 更新周期，单位：秒
     */
    @SerializedName("refresh_second")
    private Long refreshSecond;
  }
}
