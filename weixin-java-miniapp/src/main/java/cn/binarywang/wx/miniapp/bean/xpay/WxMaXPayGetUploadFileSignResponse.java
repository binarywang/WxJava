package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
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


@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"sign", "cosUrl"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayGetUploadFileSignResponse extends WxMaBaseResponse implements Serializable {
  private static final long serialVersionUID = 7495157056049312109L;


  @SerializedName("sign")
  private String sign;
  @SerializedName("cos_url")
  private String cosUrl;

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
