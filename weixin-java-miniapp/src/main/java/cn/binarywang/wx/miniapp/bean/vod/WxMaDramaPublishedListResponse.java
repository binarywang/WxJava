package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 已上架短剧列表响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaDramaPublishedListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 已上架短剧列表。 */
  private List<WxMaDramaPublishedItem> list;
}
