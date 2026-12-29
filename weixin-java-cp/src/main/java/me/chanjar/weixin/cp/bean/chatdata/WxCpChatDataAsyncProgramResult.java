package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取专区程序异步任务结果响应（/cgi-bin/chatdata/async_program_result）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99966">获取专区程序任务结果</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataAsyncProgramResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 上报异步任务结果中上报的 errcode，代表专区程序返回的错误码.
   */
  @SerializedName("response_errcode")
  private Integer responseErrcode;

  /**
   * 专区程序的输出结果，自定义 JSON 字符串.
   */
  @SerializedName("response_data")
  private String responseData;

  public static WxCpChatDataAsyncProgramResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataAsyncProgramResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
