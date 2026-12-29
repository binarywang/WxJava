package com.binarywang.wxjava.store.bean.wecom;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取关联账号企微 id 请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/wecom/api_shop_get_wecom_openid.html">获取关联账号企微id</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class WecomIdParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 企微企业 corpid（必填）
   */
  @JsonProperty("corp_id")
  private String corpId;

  /**
   * 企微成员 userid（选填，需属于 corp_id）
   */
  @JsonProperty("user_id")
  private String userId;
}
