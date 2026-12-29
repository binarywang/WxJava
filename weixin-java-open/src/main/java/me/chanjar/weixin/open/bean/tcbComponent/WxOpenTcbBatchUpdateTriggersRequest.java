package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量更新云函数触发器请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbBatchUpdateTriggersRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 函数名称（必填）.
   */
  @SerializedName("funcname")
  private String funcName;

  /**
   * 环境 ID 列表（必填）.
   */
  @SerializedName("envs")
  private List<String> envs;

  /**
   * 触发器列表（必填）.
   */
  @SerializedName("triggers")
  private List<WxOpenTcbScfTrigger> triggers;
}
