package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台代授权小程序云开发消息推送配置.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Accessors(chain = true)
public class WxOpenMaTcbCallbackConfig implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 云函数消息推送配置（不填则不更新）.
   */
  @SerializedName("function_config")
  private FunctionConfig functionConfig;

  /**
   * 云托管消息推送配置（不填则不更新）.
   */
  @SerializedName("container_config")
  private ContainerConfig containerConfig;

  @Override
  public String toString() {
    return "WxOpenMaTcbCallbackConfig(hasFunctionConfig=" + (functionConfig != null)
      + ", hasContainerConfig=" + (containerConfig != null) + ")";
  }

  /**
   * 云函数消息推送配置.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class FunctionConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 开关状态（必填）.
     */
    @SerializedName("enable")
    private Boolean enable;

    /**
     * 回调配置列表（必填）.
     */
    @SerializedName("callbacks")
    private List<CallbackItem> callbacks;

    @Override
    public String toString() {
      return "FunctionConfig(enable=" + enable
        + ", callbacksSize=" + (callbacks == null ? 0 : callbacks.size()) + ")";
    }
  }

  /**
   * 单条云函数消息回调配置项.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class CallbackItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息类型（必填）.
     */
    @SerializedName("msgType")
    private String msgType;

    /**
     * 事件类型（必填，无事件类型时传空字符串）.
     */
    @SerializedName("event")
    private String event;

    /**
     * 云环境 ID（必填）.
     */
    @SerializedName("env")
    private String env;

    /**
     * 云函数名称（必填）.
     */
    @SerializedName("functionName")
    private String functionName;

    /**
     * 开关状态（必填）.
     */
    @SerializedName("enable")
    private Boolean enable;

    @Override
    public String toString() {
      return "CallbackItem(msgType=" + msgType + ", enable=" + enable + ")";
    }
  }

  /**
   * 云托管消息推送配置.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class ContainerConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 开关状态（必填）.
     */
    @SerializedName("enable")
    private Boolean enable;

    /**
     * 云环境 ID（必填）.
     */
    @SerializedName("qbase_env")
    private String qbaseEnv;

    /**
     * 服务路径（必填）.
     */
    @SerializedName("qbase_container_path")
    private String qbaseContainerPath;

    /**
     * 文本格式：1 表示 Json，2 表示 Xml（必填）.
     */
    @SerializedName("text_mode")
    private Integer textMode;

    @Override
    public String toString() {
      return "ContainerConfig(enable=" + enable + ", textMode=" + textMode + ")";
    }
  }
}
