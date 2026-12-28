package com.github.binarywang.wxpay.bean.brandapplyment;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 品牌已授权且生效的产品权限。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandProductAuthorities implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  /** AUTHORIZATION_TYPE_HOSTING为全托管，AUTHORIZATION_TYPE_PARTLY为部分授权。 */
  @SerializedName("authorization_type")
  private String authorizationType;

  /** 已授权的产品权限，未返回时保留null。 */
  @SerializedName("authorization_product")
  private List<String> authorizationProduct;

  /** 权限更新时间，RFC3339格式。 */
  @SerializedName("update_time")
  private String updateTime;
}
