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

/**
 * 微信开放平台代授权小程序上传云函数配置请求参数.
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
public class WxOpenMaTcbUploadFuncConfigRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 配置类型：1 云调用配置，2 定时触发器配置，3 环境配置（必填）.
   */
  @SerializedName("type")
  private Integer type;

  /**
   * 云环境 ID（必填）.
   */
  @SerializedName("env")
  private String env;

  /**
   * 云函数名（必填）.
   */
  @SerializedName("function_name")
  private String functionName;

  /**
   * 配置的 JSON 字符串（必填）.
   */
  @SerializedName("config")
  private String config;

  @Override
  public String toString() {
    return "WxOpenMaTcbUploadFuncConfigRequest(type=" + type
      + ", env=" + env
      + ", functionName=" + functionName + ")";
  }
}
