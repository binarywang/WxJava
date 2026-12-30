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
 * 获取下级/下游企业 access_token 响应（/cgi-bin/corpgroup/corp/gettoken）.
 * <p>官方文档:
 * <a href="https://developer.work.weixin.qq.com/document/path/93359">企业互联</a> /
 * <a href="https://developer.work.weixin.qq.com/document/path/95816">上下游</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "accessToken")
@EqualsAndHashCode(callSuper = true)
public class WxCpCorpGroupTokenResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 获取到的下级/下游企业调用凭证，最长为 512 字节.
   */
  @SerializedName("access_token")
  private String accessToken;

  /**
   * 凭证的有效时间（秒）.
   */
  @SerializedName("expires_in")
  private Integer expiresIn;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpCorpGroupTokenResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCorpGroupTokenResult.class);
  }
}
