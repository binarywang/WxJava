package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 设置授权配置请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90602">设置授权配置</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "preAuthCode")
@Accessors(chain = true)
public class WxCpTpSetSessionInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 预授权码.
   */
  @SerializedName("pre_auth_code")
  private String preAuthCode;

  /**
   * 本次授权过程中需要用到的会话信息.
   */
  @SerializedName("session_info")
  private SessionInfo sessionInfo;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 授权会话信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class SessionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 允许进行授权的应用id（仅旧的多应用套件可传此参数）.
     */
    @SerializedName("appid")
    private List<Integer> appId;

    /**
     * 授权类型：0 正式授权，1 测试授权。默认值为0.
     */
    @SerializedName("auth_type")
    private Integer authType;
  }
}
