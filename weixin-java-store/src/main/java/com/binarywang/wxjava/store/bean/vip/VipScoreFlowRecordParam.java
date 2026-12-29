package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取用户积分流水请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/vip/api_getuserscoreflowrecord.html">获取用户积分流水</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class VipScoreFlowRecordParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 用户 openid（必填）
   */
  @JsonProperty("openid")
  private String openid;

  /**
   * 当前页，从 1 开始（必填）
   */
  @JsonProperty("page_num")
  private Integer pageNum;

  /**
   * 每页数量（必填，正整数）
   */
  @JsonProperty("page_size")
  private Integer pageSize;
}
