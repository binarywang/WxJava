package cn.binarywang.wx.miniapp.bean.cloud;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 获取腾讯云API调用凭证结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2020-01-27
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"secretId", "secretKey", "token"})
public class WxCloudGetQcloudTokenResult implements Serializable {
  private static final long serialVersionUID = -1505786395531138286L;

  /**
   * secretid
   */
  @SerializedName("secretid")
  private String secretId;

  /**
   * secretkey
   */
  @SerializedName("secretkey")
  private String secretKey;

  /**
   * token
   */
  @SerializedName("token")
  private String token;

  /**
   * 过期时间戳
   */
  @SerializedName("expired_time")
  private Long expiredTime;
}
