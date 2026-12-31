package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获客助手组件获取代支付流水响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99602">获取代支付流水</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "billList")
public class WxCpTpCustomerAcquisitionBillListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("bill_list")
  private List<BillItem> billList;

  public static WxCpTpCustomerAcquisitionBillListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpCustomerAcquisitionBillListResult.class);
  }

  /**
   * 代支付流水记录.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"linkId", "state", "price"})
  public static class BillItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("timestamp")
    private Long timestamp;

    @SerializedName("link_id")
    private String linkId;

    @SerializedName("state")
    private String state;

    @SerializedName("price")
    private Long price;
  }
}
