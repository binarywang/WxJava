package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 获取章节信息的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelGetChapterResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 章节资料。 */
  private WxMaNovelChapterInfo chapter;
}
