package cn.binarywang.wx.miniapp.bean.trade;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 交易体验分及扣分记录。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaTradePenaltyListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 本页扣分记录。 */
  private List<WxMaTradePenaltyRecord> appealList;

  /** 当前交易体验分。 */
  private BigDecimal currentScore;

  /** 扣分记录总数。 */
  private Long totalNum;
}
