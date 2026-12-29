package com.binarywang.wxjava.store.bean.open;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 连接小程序上传资料响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/basic/api_uploadec.html">上传资料</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OpenUploadResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 文件 media_id
   */
  @JsonProperty("media_id")
  private String mediaId;
}
