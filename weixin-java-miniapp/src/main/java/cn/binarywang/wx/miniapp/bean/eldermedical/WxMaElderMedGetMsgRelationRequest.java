package cn.binarywang.wx.miniapp.bean.eldermedical;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医查询用户开通状态请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_cityservice_getmsgrelation.html">查询用户是否开通</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaElderMedGetMsgRelationRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 业务 id，长辈就医业务填 130。 */
  @SerializedName("business_id")
  private String businessId = "130";

  /** 微信用户 openid。 */
  @SerializedName("open_id")
  private String openId;
}
