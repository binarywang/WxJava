package me.chanjar.weixin.mp.bean.template;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 被拦截的模板消息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpBlockedTemplateResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("errcode")
  private Integer errcode;

  @SerializedName("errmsg")
  private String errmsg;

  @SerializedName("msginfo")
  private Message msginfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 记录ID，兼容数值及字符串。 */
    @SerializedName("id")
    private String id;

    @SerializedName("tmpl_msg_id")
    private String tmplMsgId;

    @SerializedName("title")
    private String title;

    @SerializedName("content")
    private String content;

    @SerializedName("send_timestamp")
    private Long sendTimestamp;

    @SerializedName("openid")
    private String openId;
  }
}
