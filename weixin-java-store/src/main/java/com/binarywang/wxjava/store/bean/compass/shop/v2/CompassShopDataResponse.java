package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 罗盘数据响应及其备妥状态。 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class CompassShopDataResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("data_status")
  private DataStatus dataStatus;

  /** 数据检查结果及昨日数据的准备状态。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class DataStatus extends WxStoreBaseResponse {
    private static final long serialVersionUID = 1L;

    private Boolean checked;

    private String yesterday;

    @JsonProperty("yesterday_ready")
    private Boolean yesterdayReady;
  }
}
