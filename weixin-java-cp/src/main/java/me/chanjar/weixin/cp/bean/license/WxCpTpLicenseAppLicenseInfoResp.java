package me.chanjar.weixin.cp.bean.license;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 获取应用的接口许可状态响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/95844">获取应用的接口许可状态</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseAppLicenseInfoResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * license检查开启状态。0：未开启，1：已开启.
   */
  @SerializedName("license_status")
  private Integer licenseStatus;

  /**
   * 应用license试用期信息.
   */
  @SerializedName("trail_info")
  private TrailInfo trailInfo;

  /**
   * 接口开启拦截校验时间（秒级时间戳）.
   */
  @SerializedName("license_check_time")
  private Long licenseCheckTime;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 应用许可状态信息
   */
  public static WxCpTpLicenseAppLicenseInfoResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseAppLicenseInfoResp.class);
  }

  /**
   * 试用期信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class TrailInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 接口许可试用开始时间.
     */
    @SerializedName("start_time")
    private Long startTime;

    /**
     * 接口许可试用到期时间.
     */
    @SerializedName("end_time")
    private Long endTime;
  }
}
