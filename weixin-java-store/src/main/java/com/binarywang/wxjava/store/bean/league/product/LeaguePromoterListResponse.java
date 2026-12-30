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
 * 获取带货者列表响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoterlist.html">获取带货者列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LeaguePromoterListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 带货者总数
   */
  @JsonProperty("total_num")
  private Long totalNum;

  /**
   * 后面是否还有（true: 还有内容; false: 已结束）
   */
  @JsonProperty("continue_flag")
  private Boolean continueFlag;

  /**
   * 带货者列表信息
   */
  @JsonProperty("list")
  private List<PromoterItem> list;

  /**
   * 带货者列表项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PromoterItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 带货者 appid
     */
    @JsonProperty("talent_appid")
    private String talentAppid;

    /**
     * 带货者昵称
     */
    @JsonProperty("nickname")
    private String nickname;
  }
}
