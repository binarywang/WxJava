package cn.binarywang.wx.miniapp.bean.eldermedical;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医查询用户实名请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_cityservice_getmedrealname.html">查询用户实名API</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaElderMedGetRealNameRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 业务方 appid。 */
  @SerializedName("app_id")
  private String appId;

  /** 微信用户 openid。 */
  @SerializedName("open_id")
  private String openId;

  /** 实名信息 code，对应 url 中的 wxmed_authcode，有效期 10 分钟。 */
  @SerializedName("wxmed_authcode")
  private String wxmedAuthcode;
}
