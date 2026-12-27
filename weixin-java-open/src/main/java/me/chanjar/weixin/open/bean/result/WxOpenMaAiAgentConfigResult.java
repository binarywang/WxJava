package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小程序微信 AI 设置，保留微信返回的原始枚举值。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaAiAgentConfigResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 微信 AI 总开关 */
  @SerializedName("ai_gui_switch")
  private String aiGuiSwitch;

  /** 开发模式 */
  @SerializedName("self_access_switch")
  private String selfAccessSwitch;

  /** 自动模式 */
  @SerializedName("auto_mcp_switch")
  private String autoMcpSwitch;
}
