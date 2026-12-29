package com.binarywang.wxjava.store.bean.product.stock;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 批量获取商品全量库存响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-product/stock/api_batchgetstockv2.html">批量获取商品全量库存</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class StockBatchV2Response extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 响应数据
   */
  @JsonProperty("data")
  private StockData data;

  /**
   * 商品全量库存数据体.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class StockData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品全量库存列表
     */
    @JsonProperty("spu_stock_list")
    private List<SpuStock> spuStockList;
  }

  /**
   * 单个商品全量库存信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SpuStock implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 ID
     */
    @JsonProperty("product_id")
    private String productId;

    /**
     * 库存状态：1=可售，2=售罄，20=库存未初始化
     */
    @JsonProperty("stock_status")
    private Integer stockStatus;

    /**
     * 各库存类型汇总后的 SKU 库存
     */
    @JsonProperty("total_sku_stock")
    private List<SkuStock> totalSkuStock;

    /**
     * 按库存类型拆分的 SKU 库存
     */
    @JsonProperty("stock_type_list")
    private List<StockTypeInfo> stockTypeList;
  }

  /**
   * 按库存类型拆分的库存信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class StockTypeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 库存类型：0=自营，1=达人专属，2=B2C活动，4=活动，5=限时抢购2.0，6=直播专享2.0，7=商家自定义活动，9=定供库存
     */
    @JsonProperty("stock_type")
    private Integer stockType;

    /**
     * 库存类型 id，自营为空
     */
    @JsonProperty("stock_type_id")
    private String stockTypeId;

    /**
     * 该库存类型下的 SKU 库存
     */
    @JsonProperty("sku_stock")
    private List<SkuStock> skuStock;
  }

  /**
   * SKU 库存明细.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SkuStock implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * skuID
     */
    @JsonProperty("sku_id")
    private String skuId;

    /**
     * 普通/通用库存数量
     */
    @JsonProperty("normal_stock_num")
    private Long normalStockNum;

    /**
     * 限时抢购库存数量（已废弃，默认返回 0）
     */
    @JsonProperty("limited_discount_stock_num")
    private Long limitedDiscountStockNum;

    /**
     * 区域库存列表
     */
    @JsonProperty("warehouse_stocks")
    private List<WarehouseStock> warehouseStocks;

    /**
     * 达人专属计划营销库存数量
     */
    @JsonProperty("finder_total_num")
    private Long finderTotalNum;

    /**
     * 库存总量
     */
    @JsonProperty("total_stock_num")
    private Long totalStockNum;

    /**
     * 直播预热专属库存（已废弃，默认返回 0）
     */
    @JsonProperty("exclusive_num")
    private Long exclusiveNum;
  }

  /**
   * 区域库存明细.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class WarehouseStock implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 区域库存外部 id
     */
    @JsonProperty("out_warehouse_id")
    private String outWarehouseId;

    /**
     * 区域库存数量
     */
    @JsonProperty("num")
    private Long num;

    /**
     * 区域库存的锁定库存（已下单未支付的库存）数量
     */
    @JsonProperty("lock_stock")
    private Long lockStock;
  }
}
