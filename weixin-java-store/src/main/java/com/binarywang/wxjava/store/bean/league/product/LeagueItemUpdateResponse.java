package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 更新联盟推广计划信息响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_upditem.html">更新联盟推广计划信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LeagueItemUpdateResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 推广计划 ID
   */
  @JsonProperty("promotion_plan_id")
  private Long promotionPlanId;

  /**
   * 更新失败的达人 AppID 列表
   */
  @JsonProperty("fail_talent_appids")
  private List<String> failTalentAppids;
}
