package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @date 2025-07-23
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"wxpayUrl"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayGetUploadFileSignRequest implements Serializable {
  private static final long serialVersionUID = 7495157056049312108L;
  @SerializedName("env")
  private Integer env;
  @SerializedName("wxpay_url")
  private String wxpayUrl;
  @SerializedName("convert_cos")
  private Boolean convertCos;
  @SerializedName("complaint_id")
  private String complaintId;


  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
