package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 编辑带货者请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_updatetalent.html">编辑带货者</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class TalentUpdateParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 带货者 appid（必填）
   */
  @JsonProperty("talent_appid")
  private String talentAppid;

  /**
   * 编辑操作类型（必填：1-拉黑带货者，2-取消拉黑带货者）
   */
  @JsonProperty("upd_talent_type")
  private Integer updTalentType;
}
