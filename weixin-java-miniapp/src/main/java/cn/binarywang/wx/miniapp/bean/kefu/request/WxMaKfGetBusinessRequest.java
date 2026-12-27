package cn.binarywang.wx.miniapp.bean.kefu.request;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 查询单个客服子商户的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaKfGetBusinessRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 子商户 ID，与账号名二选一。 */
  @JsonAdapter(WxMaKfBusinessIdAdapter.class)
  @SerializedName("business_id")
  private String businessId;

  /** 商户账号名，与子商户 ID 二选一。 */
  @SerializedName("account_name")
  private String accountName;
}
