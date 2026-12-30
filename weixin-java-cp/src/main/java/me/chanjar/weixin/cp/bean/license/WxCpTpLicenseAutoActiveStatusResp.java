package me.chanjar.weixin.cp.bean.license;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 查询企业的许可自动激活状态响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/95874">查询企业的许可自动激活状态</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseAutoActiveStatusResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 许可自动激活状态。0：关闭，1：打开.
   */
  @SerializedName("auto_active_status")
  private Integer autoActiveStatus;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 许可自动激活状态
   */
  public static WxCpTpLicenseAutoActiveStatusResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseAutoActiveStatusResp.class);
  }
}
