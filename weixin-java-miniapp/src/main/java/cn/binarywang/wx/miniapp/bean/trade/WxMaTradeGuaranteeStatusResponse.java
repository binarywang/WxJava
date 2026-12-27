package cn.binarywang.wx.miniapp.bean.trade;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 交易保障标的激活情况。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaTradeGuaranteeStatusResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 交易保障标是否激活。 */
  private Boolean isActived;

  /** 保障标的状态说明。 */
  private String msg;

  /** 尚未开通交易保障标的原因。 */
  private List<String> reasons;
}
