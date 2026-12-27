package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 短剧变现类型查询响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaDramaMonetizationListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 短剧变现配置。 */
  private List<WxMaDramaMonetizationItem> list;
}
