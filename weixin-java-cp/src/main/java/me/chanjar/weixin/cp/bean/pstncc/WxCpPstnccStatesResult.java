package me.chanjar.weixin.cp.bean.pstncc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 紧急通知应用获取接听状态响应（/cgi-bin/pstncc/getstates）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91628">获取接听状态</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpPstnccStatesResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 是否已接听：0 未接听，1 已接听.
   */
  @SerializedName("istalked")
  private Integer isTalked;

  /**
   * 呼叫发起时间戳（秒）.
   */
  @SerializedName("calltime")
  private Long callTime;

  /**
   * 通话时长，单位秒（s）.
   */
  @SerializedName("talktime")
  private Integer talkTime;

  /**
   * 呼叫结果状态：0 正常结束，1 振铃，2 接听，3 通话中，4 呼叫超时等.
   */
  @SerializedName("reason")
  private Integer reason;

  public static WxCpPstnccStatesResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpPstnccStatesResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
