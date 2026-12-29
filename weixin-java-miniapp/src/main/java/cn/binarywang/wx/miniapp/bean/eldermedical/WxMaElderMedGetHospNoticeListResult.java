package cn.binarywang.wx.miniapp.bean.eldermedical;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医查询医院公告列表响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_intp_eldermed_gethospnoticelist.html">查询所有公告</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaElderMedGetHospNoticeListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 公告列表。 */
  @SerializedName("notice_list")
  private List<NoticeItem> noticeList;

  /** 可以预览草稿的用户 openid 列表（兼容顶层字段定义）。 */
  @SerializedName("preview_openid")
  private List<String> previewOpenid;

  /** 单条医院公告信息。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class NoticeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 公告 ID。 */
    @SerializedName("notice_id")
    private Long noticeId;

    /** 公告内容。 */
    @SerializedName("content")
    private String content;

    /** 公告状态：DRAFT-草稿，PUBLIC-发布。 */
    @SerializedName("status")
    private String status;

    /** 可以预览草稿的用户 openid 列表。 */
    @SerializedName("preview_openid")
    private List<String> previewOpenid;
  }
}
