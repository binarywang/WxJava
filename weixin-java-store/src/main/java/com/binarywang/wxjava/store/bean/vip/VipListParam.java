package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 获取会员列表参数.
 *
 * @author : zhenyun.su
 * @since : 2023/10/8
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VipListParam implements Serializable {

  private static final long serialVersionUID = 7503422865410116202L;
  @JsonProperty("need_phone_number")
  private Boolean needPhoneNumber;

  @JsonProperty("page_num")
  private Integer pageNum;

  @JsonProperty("page_size")
  private Integer pageSize;

  /** 分页游标，第一页填 0 */
  @JsonProperty("last_id")
  private Long lastId;

  /** 使用 last_id 模式时是否无需返回 total_num */
  @JsonProperty("no_need_total_num")
  private Boolean noNeedTotalNum;

  /**
   * 构造基础分页参数（保留原 3 参构造器兼容）.
   */
  public VipListParam(Boolean needPhoneNumber, Integer pageNum, Integer pageSize) {
    this(needPhoneNumber, pageNum, pageSize, null, null);
  }

}
