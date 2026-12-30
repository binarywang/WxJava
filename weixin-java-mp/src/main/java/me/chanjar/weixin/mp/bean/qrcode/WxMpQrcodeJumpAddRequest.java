package me.chanjar.weixin.mp.bean.qrcode;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 增加或修改二维码规则请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpadd.html">增加或修改二维码规则</a>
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
public class WxMpQrcodeJumpAddRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 二维码规则（必填）
   */
  @SerializedName("prefix")
  private String prefix;

  /**
   * 扫服务号二维码跳转的小程序 appid（“扫服务号二维码打开小程序”规则必传）
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 小程序功能页面（必填）
   */
  @SerializedName("path")
  private String path;

  /**
   * 编辑标志位（必填）：0 表示新增二维码规则，1 表示修改已有二维码规则（已发布的规则不支持修改）
   */
  @SerializedName("is_edit")
  private Integer isEdit;

  /**
   * 测试范围（“扫普通二维码打开小程序”规则必传）：1 开发版；2 体验版；3 正式版
   */
  @SerializedName("open_version")
  private Integer openVersion;

  /**
   * 测试链接（选填），至多 5 个用于测试的二维码完整链接
   */
  @SerializedName("debug_url")
  private List<String> debugUrl;

  /**
   * 是否独占子规则（“扫普通二维码打开小程序”规则必传）：1 为不占用，2 为占用
   */
  @SerializedName("permit_sub_rule")
  private Integer permitSubRule;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
