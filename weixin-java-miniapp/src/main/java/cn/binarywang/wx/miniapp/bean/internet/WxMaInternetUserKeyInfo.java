package cn.binarywang.wx.miniapp.bean.internet;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <pre>
 * 【小程序-服务端-网络】用户加密key信息.
 *  文档地址：https://developers.weixin.qq.com/miniprogram/dev/server/API/user-info/internet/api_getuserencryptkey.html
 * </pre>
 *
 * @author <a href="https://github.com/chutian0124">chutian0124</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"encryptKey", "iv"})
public class WxMaInternetUserKeyInfo implements Serializable {
  private static final long serialVersionUID = 117922490907396705L;
  /**
   * 加密key（toString 脱敏排除）
   */
  @SerializedName("encrypt_key")
  private String encryptKey;

  /**
   * key的版本号
   */
  private Integer version;

  /**
   * 剩余有效时间
   */
  @SerializedName("expire_in")
  private Long expireIn;

  /**
   * 加密iv（toString 脱敏排除）
   */
  private String iv;

  /**
   * 创建key的时间戳
   */
  @SerializedName("create_time")
  private Long createTime;
}
