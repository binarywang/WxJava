package com.binarywang.wxjava.store.bean.image;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 按场景上传图片的返回结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UploadImageV2Response extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("img_info")
  private StoreImageInfo imgInfo;
}
