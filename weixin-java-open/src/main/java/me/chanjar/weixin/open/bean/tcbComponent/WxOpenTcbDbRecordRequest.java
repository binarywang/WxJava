package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台批量代云开发数据库记录管理请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbDbRecordRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 操作类型：insert、delete、update、query（必填）. */
  @SerializedName("action")
  private String action;

  /** 环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 数据库操作语句（必填）. */
  @SerializedName("query")
  private String query;

  @Override
  public String toString() {
    return "WxOpenTcbDbRecordRequest(action=" + action + ", env=" + env + ")";
  }
}
