package com.binarywang.wxjava.store.bean.supplier;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 代发单详情响应。
 *
 * @author <a href="https://github.com/github-copilot">GitHub Copilot</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "dropshipInfo")
public class DropshipDetailResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 5548774863400272707L;

  @JsonProperty("dropship_info")
  private DropshipInfo dropshipInfo;
}
