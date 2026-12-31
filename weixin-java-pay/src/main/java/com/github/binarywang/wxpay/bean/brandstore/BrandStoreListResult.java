package com.github.binarywang.wxpay.bean.brandstore;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 查询品牌门店列表响应.
 * <pre>
 *   文档地址：https://pay.weixin.qq.com/doc/v3/partner/4016756674
 * </pre>
 */
@Data
public class BrandStoreListResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 品牌ID.
   */
  @SerializedName("brand_id")
  private String brandId;

  /**
   * 品牌门店列表.
   */
  @SerializedName("data")
  private List<BrandStoreResult> data;

  /**
   * 分页起始位置.
   */
  @SerializedName("offset")
  private Integer offset;

  /**
   * 分页条数.
   */
  @SerializedName("limit")
  private Integer limit;

  /**
   * 总条数.
   */
  @SerializedName("total_count")
  private Integer totalCount;
}
