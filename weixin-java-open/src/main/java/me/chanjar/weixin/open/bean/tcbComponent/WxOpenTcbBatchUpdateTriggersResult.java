package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.util.List;

/**
 * 微信开放平台批量更新云函数触发器返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbBatchUpdateTriggersResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 更新失败环境列表.
   */
  @SerializedName("err_list")
  private List<WxOpenTcbBatchUploadScfResult.FailEnv> errList;
}
