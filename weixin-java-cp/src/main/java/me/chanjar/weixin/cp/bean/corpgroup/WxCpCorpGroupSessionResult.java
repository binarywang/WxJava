package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取下级/下游企业小程序 session 响应（/cgi-bin/miniprogram/transfer_session）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93355">获取下级/下游企业小程序session</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "sessionKey")
@EqualsAndHashCode(callSuper = true)
public class WxCpCorpGroupSessionResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 下级/下游企业用户的 ID.
   */
  @SerializedName("userid")
  private String userId;

  /**
   * 属于下级/下游企业的会话密钥.
   */
  @SerializedName("session_key")
  private String sessionKey;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpCorpGroupSessionResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCorpGroupSessionResult.class);
  }
}
