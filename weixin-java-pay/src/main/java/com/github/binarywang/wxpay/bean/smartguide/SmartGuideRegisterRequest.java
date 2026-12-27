package com.github.binarywang.wxpay.bean.smartguide;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 注册服务人员，除子商户号和群活码外均为必填。 */
@Getter
@Setter
@Accessors(chain = true)
public class SmartGuideRegisterRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务商代调用时填写特约商户号。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 企业ID。 */
  @SerializedName("corpid")
  private String corpId;

  /** 门店ID。 */
  @SerializedName("store_id")
  private Long storeId;

  /** 企业微信成员ID。 */
  @SerializedName("userid")
  private String userId;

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
