package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信云托管服务 ES 配置信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCloudRunEsInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * ES 的 ID.
   */
  @SerializedName("id")
  private Long id;

  /**
   * secret 名字.
   */
  @SerializedName("secret_name")
  private String secretName;

  /**
   * IP 地址.
   */
  @SerializedName("ip")
  private String ip;

  /**
   * 端口.
   */
  @SerializedName("port")
  private Integer port;

  /**
   * 索引.
   */
  @SerializedName("index")
  private String index;

  /**
   * 用户名.
   */
  @SerializedName("account")
  private String account;

  /**
   * 密码.
   */
  @SerializedName("password")
  private String password;

  @Override
  public String toString() {
    return "WxOpenCloudRunEsInfo(id=" + id + ", ip=" + ip + ", port=" + port + ", index=" + index + ")";
  }
}
