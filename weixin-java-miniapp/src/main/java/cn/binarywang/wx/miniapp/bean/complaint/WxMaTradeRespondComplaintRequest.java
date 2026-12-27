package cn.binarywang.wx.miniapp.bean.complaint;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.List;

/** 商家回应交易保障投诉的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaTradeRespondComplaintRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 投诉单号，按微信协议传精确 JSON 整数。 */
  private BigInteger complaintOrderId;

  /** 凭证文字，与媒体 ID 列表二选一。 */
  private String content;

  /** 图片素材 ID 列表，与凭证文字二选一。 */
  private List<String> mediaIdList;

  /** 商家操作。1 为同意和解，2 为拒绝和解。 */
  private Integer bussiHandle;
}
