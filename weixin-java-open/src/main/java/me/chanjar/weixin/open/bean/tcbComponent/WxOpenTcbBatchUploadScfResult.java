package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量创建云函数返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbBatchUploadScfResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 失败环境列表.
   */
  @SerializedName("fail_env_list")
  private List<FailEnv> failEnvList;

  @Data
  public static class FailEnv implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 环境 ID.
     */
    @SerializedName("env")
    private String env;

    /**
     * 错误信息.
     */
    @SerializedName("errmsg")
    private String errmsg;
  }
}
