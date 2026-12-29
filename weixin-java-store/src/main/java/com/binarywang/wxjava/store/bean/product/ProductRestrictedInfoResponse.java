package com.binarywang.wxjava.store.bean.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 获取商品受限场景信息响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-product/shop/api_getproductrestrictedinfo.html">获取商品受限场景信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ProductRestrictedInfoResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 响应数据
   */
  @JsonProperty("data")
  private RestrictedData data;

  /**
   * 受限信息数据体.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class RestrictedData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品受限信息列表，按请求 product_ids 顺序对齐；缺失的 product_id 不在列表中
     */
    @JsonProperty("restricted_info_list")
    private List<RestrictedInfo> restrictedInfoList;
  }

  /**
   * 单个商品受限信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class RestrictedInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 ID
     */
    @JsonProperty("product_id")
    private Long productId;

    /**
     * 受限场景列表（同场景多来源保留全部条目）
     */
    @JsonProperty("scene_info")
    private List<SceneInfo> sceneInfo;
  }

  /**
   * 受限场景及策略来源条目.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SceneInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 受限场景：1=直播间，2=短视频，3=店铺主页及达人橱窗，4=搜索，5=广告，6=订单及卡片，7=优选联盟，8=商品推荐，9=商品售卖，10=隐藏不合规信息
     */
    @JsonProperty("scene")
    private Integer scene;

    /**
     * 策略来源：1=上架策略-低风险，2=上架策略-相似品，3=上架策略-隐藏图片，4=试运营类目，5=橱窗隐藏，6=极简模式，7=售卖限制，8=库存限制（优选联盟观察期）
     */
    @JsonProperty("source")
    private Integer source;
  }
}
