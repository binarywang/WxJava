package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取专区程序日志打印级别响应（/cgi-bin/chatdata/get_log_level）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100108">获取当前日志打印级别</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataLogLevelResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  public static final int LOG_LEVEL_ERR = 1;
  public static final int LOG_LEVEL_INFO = 2;
  public static final int LOG_LEVEL_DBG = 3;

  /**
   * 日志级别：1 - ERR，2 - INFO，3 - DBG.
   */
  @SerializedName("log_level")
  private Integer logLevel;

  public static WxCpChatDataLogLevelResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataLogLevelResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
