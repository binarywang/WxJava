package me.chanjar.weixin.cp.bean.pstncc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 紧急通知应用发起语音电话响应（/cgi-bin/pstncc/call）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91627">发起语音电话</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpPstnccCallResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 自动语音来电呼叫状态列表.
   */
  @SerializedName("states")
  private List<CallState> states;

  public static WxCpPstnccCallResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpPstnccCallResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单用户呼叫状态.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CallState implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 呼叫结果状态：0 成功发起呼叫，非 0 则失败.
     */
    @SerializedName("code")
    private Integer code;

    /**
     * 唯一标识一通呼叫的 ID.
     */
    @SerializedName("callid")
    private String callId;

    /**
     * 用户 ID.
     */
    @SerializedName("userid")
    private String userId;
  }
}
