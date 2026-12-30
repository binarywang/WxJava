package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取带货者详情信息响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoter.html">获取带货者详情信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LeaguePromoterGetResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 带货者详细信息
   */
  @JsonProperty("talent")
  private TalentDetail talent;

  /**
   * 带货者详情主体
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TalentDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 带货者基础信息
     */
    @JsonProperty("base_talent_info")
    private BaseTalentInfo baseTalentInfo;

    /**
     * 带货者数据信息
     */
    @JsonProperty("data")
    private TalentData data;

    /**
     * 带货者特征信息
     */
    @JsonProperty("feature_info")
    private FeatureInfo featureInfo;
  }

  /**
   * 带货者基础信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class BaseTalentInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 带货者昵称
     */
    @JsonProperty("nickname")
    private String nickname;

    /**
     * 带货者头像
     */
    @JsonProperty("head_img")
    private String headImg;

    /**
     * 带货者 appid
     */
    @JsonProperty("talent_appid")
    private String talentAppid;
  }

  /**
   * 带货者带货数据统计
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TalentData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 累计销售额
     */
    @JsonProperty("total_sale_gmv")
    private Long totalSaleGmv;

    /**
     * 近 30 日销售额
     */
    @JsonProperty("sale_gmv_30d")
    private Long saleGmv30d;

    /**
     * 累计订单数
     */
    @JsonProperty("total_order_num")
    private Long totalOrderNum;

    /**
     * 近 30 日成交订单数
     */
    @JsonProperty("order_num_30d")
    private Long orderNum30d;

    /**
     * 近 30 日成交商品数
     */
    @JsonProperty("sale_product_num_30d")
    private Long saleProductNum30d;

    /**
     * 橱窗商品数
     */
    @JsonProperty("window_product_num")
    private Long windowProductNum;
  }

  /**
   * 带货者特征信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class FeatureInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 带货者等级（0-带货新人，1-一星带货者 ... 5-五星带货者）
     */
    @JsonProperty("level")
    private Integer level;

    /**
     * 是否被拉黑
     */
    @JsonProperty("is_blacklisted")
    private Boolean isBlacklisted;
  }
}
