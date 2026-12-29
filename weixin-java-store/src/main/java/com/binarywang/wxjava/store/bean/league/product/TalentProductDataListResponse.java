package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 获取带货者商品数据列表响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_gettalentproductdata.html">获取带货者商品数据列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class TalentProductDataListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 商品总数
   */
  @JsonProperty("total_num")
  private Long totalNum;

  /**
   * 后面是否还有（true：还有内容；false：已结束）
   */
  @JsonProperty("continue_flag")
  private Boolean continueFlag;

  /**
   * 商品信息列表
   */
  @JsonProperty("list")
  private List<TalentProductDataItem> list;

  /**
   * 带货者商品数据项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TalentProductDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 id
     */
    @JsonProperty("spu_id")
    private Long spuId;

    /**
     * 商品数据
     */
    @JsonProperty("product_data")
    private ProductData productData;

    /**
     * 带货者佣金信息
     */
    @JsonProperty("talent_commission_info")
    private TalentCommissionInfo talentCommissionInfo;
  }

  /**
   * 商品销售数据
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ProductData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 销售额
     */
    @JsonProperty("total_sale_gmv")
    private Long totalSaleGmv;

    /**
     * 30 天销售额
     */
    @JsonProperty("sale_gmv_30d")
    private Long saleGmv30d;

    /**
     * 成交订单数
     */
    @JsonProperty("total_order_num")
    private Long totalOrderNum;

    /**
     * 30 天成交订单数
     */
    @JsonProperty("order_num_30d")
    private Long orderNum30d;
  }

  /**
   * 带货者佣金信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TalentCommissionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 佣金类型：1-普通计划，2-定向计划，3-专属计划
     */
    @JsonProperty("commission_type")
    private Integer commissionType;

    /**
     * 佣金率[0, 1000000]，1000000 = 100%
     */
    @JsonProperty("ratio")
    private Long ratio;
  }
}
