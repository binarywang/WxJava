package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <pre>
 *  使用user_ticket获取成员详情接口返回类.
 *  Created by BinaryWang on 2018/4/22.
 *  官方文档：https://developer.work.weixin.qq.com/document/path/91122
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"userId", "name", "mobile", "email", "avatar", "qrCode", "bizMail", "address"})
public class WxCpUserDetail implements Serializable {
  private static final long serialVersionUID = -4301684507150486556L;

  /**
   * 成员UserID
   */
  @SerializedName("userid")
  private String userId;

  /**
   * 成员姓名，2022年6月20号后的新应用将不再返回此字段，旧应用正常返回
   */
  private String name;

  /**
   * 成员手机号，仅在用户同意snsapi_privateinfo授权时返回
   */
  private String mobile;

  /**
   * 性别。0表示未定义，1表示男性，2表示女性
   */
  private String gender;

  /**
   * 成员邮箱，仅在用户同意snsapi_privateinfo授权时返回
   */
  private String email;

  /**
   * 头像url。注：如果要获取小图将url最后的”/0”改成”/100”即可。仅在用户同意snsapi_privateinfo授权时返回
   */
  private String avatar;

  /**
   * 员工个人二维码（扫描可添加为外部联系人），仅在用户同意snsapi_privateinfo授权时返回
   */
  @SerializedName("qr_code")
  private String qrCode;

  /**
   * 企业邮箱，仅在用户同意snsapi_privateinfo授权时返回，2022年6月20号后的新应用将返回
   */
  @SerializedName("biz_mail")
  private String bizMail;

  /**
   * 地址，仅在用户同意snsapi_privateinfo授权时返回，2022年6月20号后的新应用将返回
   */
  private String address;

}
