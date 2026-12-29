package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台代授权小程序获取云函数列表返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbFunctionListResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 云函数总数量.
   */
  @SerializedName("total_count")
  private Long totalCount;

  /**
   * 云函数列表.
   */
  @SerializedName("functions")
  private List<FunctionInfo> functions;

  /**
   * 单个云函数信息.
   */
  @Data
  public static class FunctionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 修改时间.
     */
    @SerializedName("mod_time")
    private String modTime;

    /**
     * 创建时间.
     */
    @SerializedName("add_time")
    private String addTime;

    /**
     * 运行时（例如 Nodejs8.9）.
     */
    @SerializedName("runtime")
    private String runtime;

    /**
     * 云函数名.
     */
    @SerializedName("name")
    private String name;

    /**
     * 函数状态（例如 Active）.
     */
    @SerializedName("status")
    private String status;
  }
}
