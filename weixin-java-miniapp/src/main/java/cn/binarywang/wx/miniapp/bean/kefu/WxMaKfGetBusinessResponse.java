package cn.binarywang.wx.miniapp.bean.kefu;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 单个客服子商户的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaKfGetBusinessResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 子商户资料。 */
  @SerializedName("business_info")
  private WxMaKfBusinessInfo businessInfo;
}
