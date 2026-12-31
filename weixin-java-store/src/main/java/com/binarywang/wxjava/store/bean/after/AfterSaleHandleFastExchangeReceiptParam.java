package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "mediaFiles")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AfterSaleHandleFastExchangeReceiptParam extends AfterSaleIdParam {
  private static final long serialVersionUID = 5430106715116197677L;

  @JsonProperty("act")
  private Integer act;

  @JsonProperty("reject_reason")
  private String rejectReason;

  @JsonProperty("reject_reason_type")
  private Integer rejectReasonType;

  @JsonProperty("merchant_text")
  private String merchantText;

  @JsonProperty("reject_confirm_exchange")
  private List<String> rejectConfirmExchange;

  /** 举证材料列表，支持图片和视频（C2C 链接） */
  @JsonProperty("media_files")
  private List<AfterSaleMediaFile> mediaFiles;
}
