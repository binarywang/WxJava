package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取带货者详情信息请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoter.html">获取带货者详情信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LeaguePromoterGetParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 带货者 appid（与 talentSearchKey 至少填写一个）
   */
  @JsonProperty("talent_appid")
  private String talentAppid;

  /**
   * 带货者搜索参数，支持带货者 appid 和视频号 finder_id
   */
  @JsonProperty("talent_search_key")
  private String talentSearchKey;
}
