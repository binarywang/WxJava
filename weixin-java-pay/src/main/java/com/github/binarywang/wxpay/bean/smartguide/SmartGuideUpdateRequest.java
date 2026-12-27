package com.github.binarywang.wxpay.bean.smartguide;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 更新服务人员，未赋值的字段保持不变。 */
@Getter
@Setter
@Accessors(chain = true)
public class SmartGuideUpdateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务商代调用时填写特约商户号。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 姓名明文。 */
  @SpecEncrypt
  @SerializedName("name")
  private String name;

  /** 手机号码明文。 */
  @SpecEncrypt
  @SerializedName("mobile")
  private String mobile;

  /** 员工个人二维码URL。 */
  @SerializedName("qr_code")
  private String qrCode;

  /** 头像URL。 */
  @SerializedName("avatar")
  private String avatar;

  /** 群活码URL。 */
  @SerializedName("group_qrcode")
  private String groupQrcode;
}
