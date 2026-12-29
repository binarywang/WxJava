package com.github.binarywang.wxpay.bean.ecommerce;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 平台收付通 - 查询主体下特约商户请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4033742105">查询主体下特约商户</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"certNumber"})
public class SubjectSubMerchantQueryRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 主体类型，必填（SUBJECT_TYPE_ENTERPRISE / SUBJECT_TYPE_INSTITUTIONS_CLONED / SUBJECT_TYPE_INDIVIDUAL / SUBJECT_TYPE_OTHERS / SUBJECT_TYPE_GOVERNMENT / SUBJECT_TYPE_MICRO）
   */
  @SerializedName("organization_type")
  private String organizationType;

  /**
   * 证件号码（需使用微信支付公钥或平台证书加密），必填，长度不超过512
   */
  @SpecEncrypt
  @SerializedName("cert_number")
  private String certNumber;

  /**
   * 分页大小，选填，最大不超过200，默认20
   */
  @SerializedName("limit")
  private Long limit;

  /**
   * 分页偏移，选填，从0开始计数，默认0
   */
  @SerializedName("offset")
  private Long offset;
}
