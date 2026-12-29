package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 平台收付通 - 查询主体下特约商户应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4033742105">查询主体下特约商户</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class SubjectSubMerchantQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 子商户列表
   */
  @SerializedName("data")
  private List<SubjectSubMerchantItem> data;

  /**
   * 分页偏移
   */
  @SerializedName("offset")
  private Long offset;

  /**
   * 分页大小
   */
  @SerializedName("limit")
  private Long limit;

  /**
   * 总条数
   */
  @SerializedName("total_count")
  private Long totalCount;

  /**
   * 主体下特约商户信息项.
   */
  @Data
  @NoArgsConstructor
  public static class SubjectSubMerchantItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 子商户号
     */
    @SerializedName("sub_mchid")
    private String subMchid;

    /**
     * 商户简称
     */
    @SerializedName("merchant_shortname")
    private String merchantShortname;

    /**
     * 签约完成时间（RFC 3339）
     */
    @SerializedName("sign_time")
    private String signTime;
  }
}
