package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

import java.util.List;

/**
 * @author : zhenyun.su
 * @since : 2023/10/8
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "vipInfos")
@NoArgsConstructor
public class VipListResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = -8127372979925053579L;
  @JsonProperty("list")
  private List<VipInfo> vipInfos;

  @JsonProperty("total_num")
  private Long totalNum;

  /** 最后一个元素 ID，用于下次分页请求 */
  @JsonProperty("last_id")
  private Long lastId;

  /** 是否还有下一页 */
  @JsonProperty("continue_flag")
  private Integer continueFlag;
}
