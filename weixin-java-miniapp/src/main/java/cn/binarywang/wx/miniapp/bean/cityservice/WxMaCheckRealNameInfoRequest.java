package cn.binarywang.wx.miniapp.bean.cityservice;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 城市服务校验实名信息请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_checkrealnameinfo.html">校验实名信息</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaCheckRealNameInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户在业务方下的 openid。 */
  @SerializedName("openid")
  private String openid;

  /** 需要校验的姓名。 */
  @SerializedName("real_name")
  private String realName;

  /** 需要校验的证件号。 */
  @SerializedName("cred_id")
  private String credId;

  /** 证件类型，默认为 1（身份证，目前暂只支持身份证）。 */
  @SerializedName("cred_type")
  private String credType = "1";

  /** 通过小程序回跳获取的 code 参数。 */
  @SerializedName("code")
  private String code;
}
