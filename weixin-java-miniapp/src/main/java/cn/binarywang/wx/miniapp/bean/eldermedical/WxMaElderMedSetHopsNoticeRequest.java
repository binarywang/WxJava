package cn.binarywang.wx.miniapp.bean.eldermedical;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医添加/覆盖医院公告草稿请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_sethopsnotice.html">添加公告草稿</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaElderMedSetHopsNoticeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 业务方公众号的 appid。 */
  @SerializedName("app_id")
  private String appId;

  /** 公告类型：1-挂号前的就医须知，2-来院须知。 */
  @SerializedName("notice_type")
  private Integer noticeType;

  /** 公告内容，长度限制 3000 个字符，支持富文本。 */
  @SerializedName("notice_content")
  private String noticeContent;

  /** 公告 ID，不传则新增一条草稿，传入则覆盖指定草稿内容。 */
  @SerializedName("notice_id")
  private Long noticeId;
}
