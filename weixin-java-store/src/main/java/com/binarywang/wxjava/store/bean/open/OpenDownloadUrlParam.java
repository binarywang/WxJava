package com.binarywang.wxjava.store.bean.open;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取连接小程序文件下载链接请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_getdownloadurl.html">获取文件下载链接</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class OpenDownloadUrlParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 下单用户 openid（必填）
   */
  @JsonProperty("openid")
  private String openid;

  /**
   * 用户下单的订单号（必填）
   */
  @JsonProperty("order_id")
  private String orderId;
}
