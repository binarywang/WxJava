package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取成员会话组件敏感信息隐藏配置响应（/cgi-bin/chatdata/get_hide_sensitiveinfo_config）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100139">获取成员会话组件敏感信息隐藏配置</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataHideSensitiveInfoResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 敏感信息隐藏配置.
   */
  @SerializedName("config")
  private WxCpChatDataHideSensitiveInfoConfig config;

  public static WxCpChatDataHideSensitiveInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataHideSensitiveInfoResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
