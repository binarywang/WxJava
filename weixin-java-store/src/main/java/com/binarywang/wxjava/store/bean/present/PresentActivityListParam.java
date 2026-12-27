package com.binarywang.wxjava.store.bean.present;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 礼物活动的分页和筛选参数。 */
@Data
public class PresentActivityListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 分页偏移量。 */
  private Integer offset;
  /** 每页条数，最大 100。 */
  private Integer limit;
  @JsonProperty("shop_appid")
  private String shopAppId;
  /** 1 未开始，2 进行中，4 已开奖，5 失效。 */
  private Integer status;
  /** 0 小店授权（默认），1 自购，2 全部。 */
  private Integer type;
}
