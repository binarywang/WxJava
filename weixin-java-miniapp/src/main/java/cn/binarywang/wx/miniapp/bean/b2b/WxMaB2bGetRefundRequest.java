package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询退款请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetRefundRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  /** 必填。 */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("refund_id")
  private String refundId;
}
