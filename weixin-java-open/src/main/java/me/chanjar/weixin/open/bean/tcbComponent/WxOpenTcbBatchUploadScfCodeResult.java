package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发更新云函数代码返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbBatchUploadScfCodeResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 失败环境列表.
   */
  @SerializedName("fail_list")
  private List<FailItem> failList;

  /**
   * 更新失败环境信息.
   */
  @Data
  public static class FailItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 环境 ID.
     */
    @SerializedName("env")
    private String env;

    /**
     * 错误信息.
     */
    @SerializedName("errormsg")
    private String errormsg;
  }
}
