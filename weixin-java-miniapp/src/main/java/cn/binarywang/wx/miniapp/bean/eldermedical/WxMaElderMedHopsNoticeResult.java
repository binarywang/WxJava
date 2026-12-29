package cn.binarywang.wx.miniapp.bean.eldermedical;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医医院公告操作响应（草稿设置、预览设置与正式发布共用）。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_previewhopsnotice.html">公告草稿预览设置</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaElderMedHopsNoticeResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 公告/草稿 ID。 */
  @SerializedName("notice_id")
  private Long noticeId;
}
