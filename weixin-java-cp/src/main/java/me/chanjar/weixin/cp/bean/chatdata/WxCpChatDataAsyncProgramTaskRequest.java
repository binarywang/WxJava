package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 创建专区程序异步调用任务请求（/cgi-bin/chatdata/async_program_task）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99966">应用异步调用专区程序</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataAsyncProgramTaskRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 应用关联的程序 ID，必填.
   */
  @SerializedName("program_id")
  private String programId;

  /**
   * 程序关联的能力 ID，必填.
   */
  @SerializedName("ability_id")
  private String abilityId;

  /**
   * 请求的输入 JSON 字符串，要求与配置的格式匹配，必填.
   */
  @SerializedName("request_data")
  private String requestData;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
