package cn.binarywang.wx.miniapp.bean.comment;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 评价列表响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaCommentListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  private Boolean success;
  private Integer offset;
  private Long total;
  private List<WxMaCommentInfo> commentList;
}
