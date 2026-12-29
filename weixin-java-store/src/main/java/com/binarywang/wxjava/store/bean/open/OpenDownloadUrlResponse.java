package com.binarywang.wxjava.store.bean.open;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 获取连接小程序文件下载链接响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_getdownloadurl.html">获取文件下载链接</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OpenDownloadUrlResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 链接到期时间（秒级时间戳，有效期10分钟）
   */
  @JsonProperty("expire_time")
  private Long expireTime;

  /**
   * 文件下载链接
   */
  @JsonProperty("url")
  private String url;
}
