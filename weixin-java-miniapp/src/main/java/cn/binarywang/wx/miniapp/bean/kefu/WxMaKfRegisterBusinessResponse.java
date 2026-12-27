package cn.binarywang.wx.miniapp.bean.kefu;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 创建客服子商户的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaKfRegisterBusinessResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 分配给客服子商户的 ID。 */
  @SerializedName("business_id")
  private String businessId;
}
