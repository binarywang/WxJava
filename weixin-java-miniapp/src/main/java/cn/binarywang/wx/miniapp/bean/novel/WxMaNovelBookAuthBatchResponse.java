package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 批量授权响应，外层错误码描述调用结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelBookAuthBatchResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 每条授权关系的独立操作结果。 */
  private List<WxMaBaseResponse> results;
}
