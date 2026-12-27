package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 礼物活动详情。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PresentActivityResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  private Activity activity;

  /** 礼物活动和状态。 */
  @Data
  public static class Activity implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("activity_id")
    private String activityId;
    private ActivityInfo info;
    /** 1 未开始，2 进行中，4 已开奖，5 失效。 */
    private Integer status;
  }

  @Data
  public static class ActivityInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("basic_info")
    private BasicInfo basicInfo;
    @JsonProperty("prize_info")
    private PrizeInfo prizeInfo;
  }

  @Data
  public static class BasicInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 开始时间，秒级时间戳。 */
    @JsonProperty("activity_start_time")
    private Long activityStartTime;
    /** 结束时间，秒级时间戳。 */
    @JsonProperty("activity_end_time")
    private Long activityEndTime;
    @JsonProperty("shop_info")
    private ShopInfo shopInfo;
  }

  @Data
  public static class ShopInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nickname;
    @JsonProperty("appid")
    private String appId;
  }

  @Data
  public static class PrizeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_info_list")
    private List<ProductInfo> productInfoList;
    /** 自购活动对应的礼物订单号。 */
    @JsonProperty("present_order_id")
    private String presentOrderId;
  }

  @Data
  public static class ProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private String productId;
    @JsonProperty("sku_id")
    private String skuId;
    @JsonProperty("product_img_url")
    private String productImgUrl;
    @JsonProperty("product_name")
    private String productName;
    /** 售卖单价，单位为分。 */
    private Long price;
    @JsonProperty("sku_name")
    private String skuName;
    @JsonProperty("stock_num")
    private Long stockNum;
    /** 活动 SKU 剩余库存，小店授权类型返回。 */
    @JsonProperty("can_use_stock_num")
    private Long canUseStockNum;
  }
}
