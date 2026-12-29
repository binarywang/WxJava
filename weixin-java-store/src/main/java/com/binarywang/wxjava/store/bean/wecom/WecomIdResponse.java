package com.binarywang.wxjava.store.bean.wecom;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取关联账号企微 id 响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/wecom/api_shop_get_wecom_openid.html">获取关联账号企微id</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WecomIdResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 回包信息
   */
  @JsonProperty("data")
  private WecomIdData data;

  /**
   * 企微关联 id 数据
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class WecomIdData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 企业微信 id
     */
    @JsonProperty("wecom_corp_id")
    private String wecomCorpId;

    /**
     * 企业微信账号 id
     */
    @JsonProperty("wecom_user_id")
    private String wecomUserId;
  }
}
