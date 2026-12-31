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
 * 数据与智能专区高级接口获取订单列表响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101398">获取订单列表</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "orderList")
public class WxCpTpAdvancedApiListOrderResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("has_more")
  private Integer hasMore;

  @SerializedName("order_list")
  private List<OrderItem> orderList;

  public static WxCpTpAdvancedApiListOrderResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpAdvancedApiListOrderResult.class);
  }

  /**
   * 订单摘要信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "orderId")
  public static class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("order_status")
    private Integer orderStatus;

    @SerializedName("create_time")
    private Long createTime;
  }
}
