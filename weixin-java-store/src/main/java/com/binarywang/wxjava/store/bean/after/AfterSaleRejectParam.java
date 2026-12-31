package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 售后单拒绝信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "mediaFiles")
@JsonInclude(Include.NON_NULL)
public class AfterSaleRejectParam extends AfterSaleIdParam {

  private static final long serialVersionUID = -7507483859864253314L;
  /**
   * 拒绝原因
   */
  @JsonProperty("reject_reason")
  private String rejectReason;

  /**
   * 拒绝原因枚举值
   */
  @JsonProperty("reject_reason_type")
  private Integer rejectReasonType;

  /**
   * 拒绝凭证图片列表，可使用图片上传接口获取media_id
   */
  @JsonProperty("reject_certificates")
  private List<String> rejectCertificates;

  /**
   * 拒绝凭证列表，支持图片和视频（C2C 链接）
   */
  @JsonProperty("media_files")
  private List<AfterSaleMediaFile> mediaFiles;

  public AfterSaleRejectParam() {
  }

  public AfterSaleRejectParam(String afterSaleOrderId, String rejectReason) {
    super(afterSaleOrderId);
    this.rejectReason = rejectReason;
  }

  public AfterSaleRejectParam(String afterSaleOrderId, String rejectReason, Integer rejectReasonType) {
    super(afterSaleOrderId);
    this.rejectReason = rejectReason;
    this.rejectReasonType = rejectReasonType;
  }

  public AfterSaleRejectParam(String afterSaleOrderId, String rejectReason, Integer rejectReasonType,
    List<String> rejectCertificates) {
    super(afterSaleOrderId);
    this.rejectReason = rejectReason;
    this.rejectReasonType = rejectReasonType;
    this.rejectCertificates = rejectCertificates;
  }
}
