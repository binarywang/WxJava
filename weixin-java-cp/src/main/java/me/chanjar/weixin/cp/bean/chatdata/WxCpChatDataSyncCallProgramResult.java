package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 应用同步调用专区程序响应（/cgi-bin/chatdata/sync_call_program）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99965">应用同步调用专区程序</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataSyncCallProgramResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 专区程序的输出结果，自定义 JSON 字符串.
   */
  @SerializedName("response_data")
  private String responseData;

  public static WxCpChatDataSyncCallProgramResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataSyncCallProgramResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
