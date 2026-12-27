package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 作品授权关系的偏移分页响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelQueryBookAuthResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 作品授权记录。 */
  private List<WxMaNovelBookGrantInfo> results;

  /** 请求带 is_sum 时可能返回的记录总数。 */
  private Long sum;
}
