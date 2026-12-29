package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 创建专区程序异步调用任务响应（/cgi-bin/chatdata/async_program_task）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99966">应用异步调用专区程序</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataAsyncProgramTaskResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 任务 ID.
   */
  @SerializedName("jobid")
  private String jobId;

  public static WxCpChatDataAsyncProgramTaskResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataAsyncProgramTaskResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
