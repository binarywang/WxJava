package cn.binarywang.wx.miniapp.bean.eldermedical;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医正式发布医院公告请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_intp_eldermed_publichopsnotice.html">正式发布公告</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaElderMedPublicHopsNoticeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 业务方公众号的 appid。 */
  @SerializedName("app_id")
  private String appId;

  /** 公告类型：1-挂号前的就医须知，2-来院须知。 */
  @SerializedName("notice_type")
  private Integer noticeType;

  /** 公告 ID。 */
  @SerializedName("notice_id")
  private Long noticeId;
}
