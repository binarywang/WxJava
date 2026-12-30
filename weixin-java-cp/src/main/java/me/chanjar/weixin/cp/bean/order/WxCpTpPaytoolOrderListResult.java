package me.chanjar.weixin.cp.bean.order;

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
 * 获取收款订单列表响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98053">获取收款订单列表</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpPaytoolOrderListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("has_more")
  private Integer hasMore;

  @SerializedName("pay_order_list")
  private List<PayOrder> payOrderList;

  public static WxCpTpPaytoolOrderListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpPaytoolOrderListResult.class);
  }

  /**
   * 收款订单摘要.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class PayOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("custom_corpid")
    private String customCorpId;

    @SerializedName("buy_content")
    private String buyContent;

    @SerializedName("origin_price")
    private Long originPrice;

    @SerializedName("paid_price")
    private Long paidPrice;

    @SerializedName("order_status")
    private Integer orderStatus;

    @SerializedName("order_from")
    private Integer orderFrom;

    @SerializedName("creator")
    private String creator;

    @SerializedName("pay_type")
    private Integer payType;
  }
}
