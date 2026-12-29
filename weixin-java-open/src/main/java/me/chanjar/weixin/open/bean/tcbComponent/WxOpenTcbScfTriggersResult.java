package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.util.List;

/**
 * 微信开放平台批量代云开发获取云函数触发器结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbScfTriggersResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 触发器列表.
   */
  @SerializedName("triggers")
  private List<WxOpenTcbScfTrigger> triggers;
}
