package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.ToString;

/** 批量新增联盟机构推广的参数。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class HeadSupplierBatchAddParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 已开通联盟带货的机构账号 ID。 */
  @JsonProperty("headsupplier_appid")
  private String headSupplierAppId;
  /** 至多 20 个互不重复的商品。 */
  private List<Product> list;
  /** 推广开始的秒级时间戳。 */
  @JsonProperty("begin_time")
  private Long beginTime;
  /** 推广结束的秒级时间戳。 */
  @JsonProperty("end_time")
  private Long endTime;
  /** 是否永久推广。字段名沿用微信协议。 */
  @JsonProperty("is_forerver")
  private Boolean forever;

  /** 待推广的商品。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商品 ID。 */
    @JsonProperty("product_id")
    private Long productId;
    /** 推广佣金百分比，0 至 90。 */
    private BigDecimal ratio;
    /** 推广服务费百分比，0 至 90。 */
    @JsonProperty("service_ratio")
    private BigDecimal serviceRatio;
    /** 0 商家指定达人佣金，1 机构指定达人佣金。 */
    @JsonProperty("commission_type")
    private Integer commissionType;
  }
}
