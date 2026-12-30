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

/**
 * 删除已设置的二维码规则请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpdelete.html">删除已设置的二维码规则</a>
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
public class WxMpQrcodeJumpDeleteRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 二维码规则（必填）
   */
  @SerializedName("prefix")
  private String prefix;

  /**
   * 小程序 appid（删除“扫服务号二维码打开小程序”规则时必传）
   */
  @SerializedName("appid")
  private String appid;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
