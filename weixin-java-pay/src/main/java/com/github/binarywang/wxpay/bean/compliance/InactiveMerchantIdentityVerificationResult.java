package com.github.binarywang.wxpay.bean.compliance;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询不活跃商户身份核实结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012471359">查询不活跃商户身份核实结果</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class InactiveMerchantIdentityVerificationResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 特约商户号
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 核实单号
   */
  @SerializedName("verification_id")
  private String verificationId;

  /**
   * 核实单状态（PROCESSING：核实中；SUCCESS：核实成功；FAIL：核实失败）
   */
  @SerializedName("state")
  private String state;

  /**
   * 失败原因（MATERIALS_ABNORMAL：资料异常；PROCESS_TIMEOUT：单据处理超时）
   */
  @SerializedName("fail_reason")
  private String failReason;

  /**
   * 创建时间（RFC3339 格式）
   */
  @SerializedName("create_time")
  private String createTime;

  /**
   * 完成时间（RFC3339 格式）
   */
  @SerializedName("finish_time")
  private String finishTime;
}
