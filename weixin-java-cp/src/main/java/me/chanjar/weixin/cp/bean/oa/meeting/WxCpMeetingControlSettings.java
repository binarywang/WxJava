package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 进行中的会议设置，未指定的选项不发送。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingControlSettings implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 全体静音。 */
  @SerializedName("mute_all")
  private Boolean muteAll;

  /** 允许自行解除静音，仅全体静音时可设置。 */
  @SerializedName("allow_unmute_self")
  private Boolean allowUnmuteSelf;

  /** 入会静音，0关闭，1开启，2超过6人开启。 */
  @SerializedName("enable_enter_mute")
  private Integer enableEnterMute;

  /** 锁定会议。 */
  @SerializedName("meeting_locked")
  private Boolean meetingLocked;

  /** 隐藏会议号和密码。 */
  @SerializedName("hide_meeting_code_password")
  private Boolean hideMeetingCodePassword;

  /** 0自由聊天，1仅公开聊天，2仅私聊主持人。 */
  @SerializedName("allow_chat")
  private Integer allowChat;

  /** 允许发起屏幕共享。 */
  @SerializedName("allow_share_screen")
  private Boolean allowShareScreen;

  /** 会控接口按原值透传，文档中true表示仅企业成员入会。 */
  @SerializedName("allow_external_user")
  private Boolean allowExternalUser;

  /** 入会播放提示音。 */
  @SerializedName("play_ivr_on_join")
  private Boolean playIvrOnJoin;

  /** 开启等候室。 */
  @SerializedName("enable_waiting_room")
  private Boolean enableWaitingRoom;
}
