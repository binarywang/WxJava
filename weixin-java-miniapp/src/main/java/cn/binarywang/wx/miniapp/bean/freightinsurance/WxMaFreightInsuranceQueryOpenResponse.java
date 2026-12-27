package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 查询开通状态响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceQueryOpenResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("is_open")
  private Integer isOpen;
}
