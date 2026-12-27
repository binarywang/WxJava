package com.binarywang.wxjava.store.bean.video;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 申请上传视频结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VideoUploadInitResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("data")
  private Result data;

  @Data
  public static class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("video_upload_key")
    private String videoUploadKey;
  }
}
