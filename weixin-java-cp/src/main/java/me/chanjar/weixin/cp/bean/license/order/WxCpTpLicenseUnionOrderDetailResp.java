package me.chanjar.weixin.cp.bean.license.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountCount;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountDuration;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取多企业订单详情响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98893">获取多企业订单详情</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseUnionOrderDetailResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 订单详情.
   */
  @SerializedName("order")
  private OrderInfo order;

  /**
   * 是否有更多。0: 没有，1: 有.
   */
  @SerializedName("has_more")
  private Integer hasMore;

  /**
   * 分页游标.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  /**
   * 多企业购买信息列表.
   */
  @SerializedName("buy_list")
  private List<BuyInfo> buyList;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 多企业订单详情
   */
  public static WxCpTpLicenseUnionOrderDetailResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseUnionOrderDetailResp.class);
  }

  /**
   * 多企业订单主信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("order_status")
    private Integer orderStatus;

    @SerializedName("price")
    private Long price;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("pay_time")
    private Long payTime;
  }

  /**
   * 单个企业子订单购买信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class BuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("sub_order_id")
    private String subOrderId;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("account_count")
    private WxCpTpLicenseAccountCount accountCount;

    @SerializedName("account_duration")
    private WxCpTpLicenseAccountDuration accountDuration;
  }
}
