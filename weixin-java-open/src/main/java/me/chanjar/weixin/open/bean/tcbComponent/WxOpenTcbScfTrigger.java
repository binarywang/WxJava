package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信云开发云函数触发器信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbScfTrigger implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 触发器名称.
   */
  @SerializedName("trigger_name")
  private String triggerName;

  /**
   * 触发器配置（如定时表达式）.
   */
  @SerializedName("config")
  private String config;

  /**
   * 触发器类型（如 timer / Timer）.
   */
  @SerializedName("type")
  private String type;
}
