package cn.binarywang.wx.miniapp.bean.comment;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 评价操作的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaCommentOperationResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  private Boolean success;
}
