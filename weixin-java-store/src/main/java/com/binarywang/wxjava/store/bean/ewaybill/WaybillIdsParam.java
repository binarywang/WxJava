package com.binarywang.wxjava.store.bean.ewaybill;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 批量运单ID请求参数。
 *
 * @author GitHub Copilot
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "waybillIds")
@NoArgsConstructor
@AllArgsConstructor
public class WaybillIdsParam implements Serializable {
  private static final long serialVersionUID = -9030594599179993010L;

  @JsonProperty("waybill_ids")
  private List<String> waybillIds;
}
