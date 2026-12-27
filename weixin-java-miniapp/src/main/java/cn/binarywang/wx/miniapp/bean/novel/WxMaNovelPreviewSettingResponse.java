package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 查询作品的预览设置。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelPreviewSettingResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 作品预览配置。 */
  private WxMaNovelPreviewSetting setting;
}
