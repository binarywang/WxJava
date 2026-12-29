package com.binarywang.wxjava.store.bean.subsidy;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 上传国补订单发票文件响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/subsidy/invoicing/api_upload_invoice_file.html">上传国补订单发票文件</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class SubsidyUploadInvoiceFileResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 回包信息
   */
  @JsonProperty("data")
  private InvoiceFileData data;

  /**
   * 发票文件媒体信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class InvoiceFileData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 对应发票文件的 media_id
     */
    @JsonProperty("media_id")
    private String mediaId;
  }
}
