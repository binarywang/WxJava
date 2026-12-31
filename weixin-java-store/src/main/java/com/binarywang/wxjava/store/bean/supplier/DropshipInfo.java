package com.binarywang.wxjava.store.bean.supplier;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 代发单信息。
 *
 * @author <a href="https://github.com/github-copilot">GitHub Copilot</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"orderId", "supplierId", "dropshipId"})
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DropshipInfo implements Serializable {
  private static final long serialVersionUID = -7880364210849039278L;

  @JsonProperty("order_id")
  private String orderId;

  @JsonProperty("supplier_id")
  private String supplierId;

  @JsonProperty("ds_order_id")
  private String dropshipId;

  @JsonProperty("status")
  private Integer status;

  @JsonProperty("create_time")
  private Long createTime;

  @JsonProperty("update_time")
  private Long updateTime;
}
