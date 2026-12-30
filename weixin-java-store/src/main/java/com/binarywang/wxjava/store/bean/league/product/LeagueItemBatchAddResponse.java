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
 * 批量新增联盟商品响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_batchadditem.html">批量新增联盟商品</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LeagueItemBatchAddResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 每个商品的添加结果列表
   */
  @JsonProperty("result_info_list")
  private List<ResultInfo> resultInfoList;

  /**
   * 单个商品添加结果
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ResultInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 单个商品添加错误码
     */
    @JsonProperty("errcode")
    private Integer errCode;

    /**
     * 单个商品错误信息
     */
    @JsonProperty("errmsg")
    private String errMsg;

    /**
     * 推广计划 id
     */
    @JsonProperty("promotion_plan_id")
    private Long promotionPlanId;

    /**
     * 商品 id
     */
    @JsonProperty("product_id")
    private Long productId;

    /**
     * 推广佣金百分比（官方返回示例字段）
     */
    @JsonProperty("ratio")
    private Integer ratio;

    /**
     * 推广失败带货者 appid 列表
     */
    @JsonProperty("fail_talent_appids")
    private List<String> failTalentAppids;
  }
}
