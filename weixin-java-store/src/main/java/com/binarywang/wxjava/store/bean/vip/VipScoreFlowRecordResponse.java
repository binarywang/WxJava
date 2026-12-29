package com.binarywang.wxjava.store.bean.vip;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 获取用户积分流水响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/vip/api_getuserscoreflowrecord.html">获取用户积分流水</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class VipScoreFlowRecordResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 积分流水列表
   */
  @JsonProperty("list")
  private List<ScoreFlowItem> list;

  /**
   * 流水记录总数
   */
  @JsonProperty("total_num")
  private Long totalNum;

  /**
   * 积分流水项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ScoreFlowItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 积分变动值（正数为增加，负数为扣减）
     */
    @JsonProperty("score")
    private Long score;

    /**
     * 流水来源（2：下单-增加积分；5：下单-抵扣积分）
     */
    @JsonProperty("source")
    private Integer source;

    /**
     * 流水备注说明
     */
    @JsonProperty("remark")
    private String remark;
  }
}
