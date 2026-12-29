package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取专区调试模式状态响应（/cgi-bin/chatdata/check_debug_mode）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100113">获取专区调试模式状态</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataCheckDebugModeResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  public static final int STATUS_CLOSED = 1;
  public static final int STATUS_OPEN = 2;

  /**
   * 程序当前的调试模式状态：1 为关闭，2 为开启.
   */
  @SerializedName("debug_mode_status")
  private Integer debugModeStatus;

  /**
   * 判断调试模式是否处于开启状态.
   *
   * @return true 表示调试模式已开启（debug_mode_status == 2）
   */
  public boolean isDebugModeOpen() {
    return Integer.valueOf(STATUS_OPEN).equals(this.debugModeStatus);
  }

  public static WxCpChatDataCheckDebugModeResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataCheckDebugModeResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
