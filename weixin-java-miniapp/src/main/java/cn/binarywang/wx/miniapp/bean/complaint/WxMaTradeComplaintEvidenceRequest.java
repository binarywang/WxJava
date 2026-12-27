package cn.binarywang.wx.miniapp.bean.complaint;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.List;

/** 商家补充凭证或提交申诉的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaTradeComplaintEvidenceRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 投诉单号，按微信协议传精确 JSON 整数。 */
  private BigInteger complaintOrderId;

  /** 凭证文字，与媒体 ID 列表二选一。 */
  private String content;

  /** 图片素材 ID 列表，与凭证文字二选一。 */
  private List<String> mediaIdList;
}
