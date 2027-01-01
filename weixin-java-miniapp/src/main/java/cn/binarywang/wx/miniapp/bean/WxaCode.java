package cn.binarywang.wx.miniapp.bean;

import java.io.Serializable;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import static cn.binarywang.wx.miniapp.constant.WxMaConstants.DEFAULT_ENV_VERSION;

/**
 * 小程序码.
 *
 * @author Element
 * created on  2017/7/27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
public class WxaCode extends AbstractWxMaQrcodeWrapper implements Serializable {
  private static final long serialVersionUID = 1287399621649210322L;
  private static final int DEFAULT_WIDTH = 430;

  /**
   * 无参构造保留默认值，构建器未指定的可选字段仍由微信端处理。
   */
  public WxaCode() {
    this.envVersion = DEFAULT_ENV_VERSION;
    this.width = DEFAULT_WIDTH;
    this.autoColor = true;
    this.lineColor = new WxMaCodeLineColor();
  }

  private String path;

  @SerializedName("env_version")
  private String envVersion;

  @Builder.Default
  private int width = DEFAULT_WIDTH;

  @SerializedName("auto_color")
  @Builder.Default
  private boolean autoColor = true;

  @SerializedName("is_hyaline")
  @Builder.Default
  private boolean isHyaline = false;

  @SerializedName("line_color")
  @Builder.Default
  private WxMaCodeLineColor lineColor = new WxMaCodeLineColor();

  public static WxaCode fromJson(String json) {
    return WxMaGsonBuilder.create().fromJson(json, WxaCode.class);
  }

}
