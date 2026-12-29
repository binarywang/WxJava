package cn.binarywang.wx.miniapp.bean.eldermedical;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医查询用户实名响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_cityservice_getmedrealname.html">查询用户实名API</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaElderMedGetRealNameResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 加密后的实名信息（base64 后的对称加密信息）。 */
  @SerializedName("cipher_real_name")
  private String cipherRealName;

  /** 加密算法，默认：AES_256_ECB_PKCS7Padding。 */
  @SerializedName("cipher_algorithm")
  private String cipherAlgorithm;

  /** 实名信息加密 key 版本号，初始版本号为 0。 */
  @SerializedName("key_version")
  private Integer keyVersion;

  /** 业务方 appid。 */
  @SerializedName("app_id")
  private String appId;

  /** 微信用户 openid。 */
  @SerializedName("open_id")
  private String openId;
}
