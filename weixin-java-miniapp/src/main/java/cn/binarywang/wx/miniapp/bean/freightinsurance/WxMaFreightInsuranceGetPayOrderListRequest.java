package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 拉取充值订单信息请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetPayOrderListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("status_list")
  private List<Integer> statusList;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;
}
