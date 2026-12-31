package com.binarywang.wxjava.store.bean.ewaybill;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 运单ID请求参数。
 *
 * @author GitHub Copilot
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "waybillId")
@NoArgsConstructor
@AllArgsConstructor
public class WaybillIdParam implements Serializable {
  private static final long serialVersionUID = -7601452772833268240L;

  @JsonProperty("waybill_id")
  private String waybillId;
}
