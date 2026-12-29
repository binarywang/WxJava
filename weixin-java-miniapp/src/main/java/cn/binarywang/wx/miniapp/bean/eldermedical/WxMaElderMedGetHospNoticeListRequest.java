package cn.binarywang.wx.miniapp.bean.eldermedical;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医查询医院公告列表请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_intp_eldermed_gethospnoticelist.html">查询所有公告</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaElderMedGetHospNoticeListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 业务方公众号的 appid。 */
  @SerializedName("app_id")
  private String appId;

  /** 公告类型：1-挂号前的就医须知，2-来院须知。 */
  @SerializedName("notice_type")
  private Integer noticeType;
}
