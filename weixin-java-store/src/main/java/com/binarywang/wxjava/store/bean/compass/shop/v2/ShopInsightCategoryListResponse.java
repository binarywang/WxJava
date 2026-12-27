package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小店可用于洞察的类目树。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopInsightCategoryListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("biz_id")
  private String bizId;

  private List<CategoryNode> list;

  /** 一个可用于洞察的类目及其下级类目。 */
  @Data
  public static class CategoryNode implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long categoryId;

    private String categoryName;

    private List<CategoryNode> sub;
  }
}
