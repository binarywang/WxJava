package com.binarywang.wxjava.store.bean.video;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 获取视频临时链接结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VideoPlayInfoResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("data")
  private Result data;

  @Data
  public static class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("url")
    private String url;
  }
}
