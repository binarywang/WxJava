package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 查询分账回退结果响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryProfitSharingRefundResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_status")
  private Integer orderStatus;
}
