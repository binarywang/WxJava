package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 短剧合作推广处理响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaDramaPromotionResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 查询计划时返回的剧目状态。 */
  private List<WxMaDramaPromotionItem> list;
}
